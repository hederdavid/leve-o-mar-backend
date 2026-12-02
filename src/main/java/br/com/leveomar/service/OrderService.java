package br.com.leveomar.service;

import br.com.leveomar.domain.*;
import br.com.leveomar.dto.OrderDtos.*;
import br.com.leveomar.exception.BusinessException;
import br.com.leveomar.exception.ForbiddenException;
import br.com.leveomar.exception.NotFoundException;
import br.com.leveomar.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;

@Service
public class OrderService {

    private static final BigDecimal PIX_DISCOUNT_RATE = new BigDecimal("0.05");
    private static final BigDecimal BUNDLE_RATE = new BigDecimal("0.85");
    private static final ZoneId BR_ZONE = ZoneId.of("America/Sao_Paulo");

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final OrderPaymentRepository orderPaymentRepository;
    private final OrderTrackingEventRepository trackingEventRepository;
    private final BottleCertificateRepository certificateRepository;
    private final ProductRepository productRepository;
    private final CouponRepository couponRepository;
    private final UserRepository userRepository;
    private final UserBadgeRepository badgeRepository;
    private final CouponService couponService;
    private final ShippingService shippingService;
    private final DtoMapper mapper;

    public OrderService(
            OrderRepository orderRepository,
            OrderItemRepository orderItemRepository,
            OrderPaymentRepository orderPaymentRepository,
            OrderTrackingEventRepository trackingEventRepository,
            BottleCertificateRepository certificateRepository,
            ProductRepository productRepository,
            CouponRepository couponRepository,
            UserRepository userRepository,
            UserBadgeRepository badgeRepository,
            CouponService couponService,
            ShippingService shippingService,
            DtoMapper mapper
    ) {
        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
        this.orderPaymentRepository = orderPaymentRepository;
        this.trackingEventRepository = trackingEventRepository;
        this.certificateRepository = certificateRepository;
        this.productRepository = productRepository;
        this.couponRepository = couponRepository;
        this.userRepository = userRepository;
        this.badgeRepository = badgeRepository;
        this.couponService = couponService;
        this.shippingService = shippingService;
        this.mapper = mapper;
    }

    @Transactional
    public OrderResponse createOrder(CreateOrderRequest req, String authenticatedUserId) {
        Map<String, Integer> requestedQtyByProduct = new LinkedHashMap<>();
        for (CreateOrderItemRequest itemReq : req.items()) {
            requestedQtyByProduct.merge(itemReq.productId(), itemReq.quantity(), Integer::sum);
        }

        List<String> productIds = new ArrayList<>(requestedQtyByProduct.keySet());
        List<Product> lockedProducts = productRepository.findAllByIdInForUpdate(productIds);
        Map<String, Product> productMap = new HashMap<>();
        lockedProducts.forEach(p -> productMap.put(p.getId(), p));

        for (String pid : productIds) {
            Product p = productMap.get(pid);
            if (p == null || !p.isActive()) {
                throw new NotFoundException("Produto não disponível: " + pid);
            }
            int requested = requestedQtyByProduct.get(pid);
            if (p.getStock() < requested) {
                throw new BusinessException("Estoque insuficiente para \"" + p.getName() + "\". Disponível: " + p.getStock());
            }
            p.setStock(p.getStock() - requested);
        }
        productRepository.saveAll(lockedProducts);

        int bundleBottlesCount = 0;
        for (CreateOrderItemRequest itemReq : req.items()) {
            Product p = productMap.get(itemReq.productId());
            if (itemReq.isBundleItem() && p.getProductType() == ProductType.BOTTLE) {
                bundleBottlesCount += itemReq.quantity();
            }
        }
        boolean bundleEligible = bundleBottlesCount >= 3;

        BigDecimal subtotal = BigDecimal.ZERO;
        List<OrderItem> orderItems = new ArrayList<>();
        for (CreateOrderItemRequest itemReq : req.items()) {
            Product p = productMap.get(itemReq.productId());
            BigDecimal unitPrice = (itemReq.isBundleItem() && bundleEligible)
                    ? p.getPrice().multiply(BUNDLE_RATE).setScale(2, RoundingMode.HALF_UP)
                    : p.getPrice();

            subtotal = subtotal.add(unitPrice.multiply(BigDecimal.valueOf(itemReq.quantity())));

            OrderItem oi = new OrderItem();
            oi.setProduct(p);
            oi.setQuantity(itemReq.quantity());
            oi.setUnitPrice(unitPrice);
            oi.setBundleItem(itemReq.isBundleItem() && bundleEligible);

            CartCustomizationDto c = itemReq.customization();
            if (c != null) {
                oi.setGiftMessage(c.giftMessage());
                oi.setRecipientName(c.recipientName());
                oi.setDedicationText(c.dedicationText());
                oi.setIncludeCollectorCertificate(c.includeCollectorCertificate() == null || c.includeCollectorCertificate());
                oi.setGlassType(c.glassType());
                oi.setFontStyle(c.fontStyle());
                oi.setCorkType(c.corkType());
                oi.setWaxSealColor(c.waxSealColor());
            }
            orderItems.add(oi);
        }

        String appliedCouponCode = null;
        BigDecimal couponDiscount = BigDecimal.ZERO;
        if (req.couponCode() != null && !req.couponCode().isBlank()) {
            Coupon coupon = couponService.resolveValidCoupon(req.couponCode(), subtotal);
            couponDiscount = couponService.computeDiscount(coupon, subtotal);
            appliedCouponCode = coupon.getCode();
            coupon.setUsedCount(coupon.getUsedCount() + 1);
            couponRepository.save(coupon);
        }

        BigDecimal pixDiscount = BigDecimal.ZERO;
        if (req.paymentMethod() == PaymentMethod.PIX) {
            BigDecimal baseAfterCoupon = subtotal.subtract(couponDiscount).max(BigDecimal.ZERO);
            pixDiscount = baseAfterCoupon.multiply(PIX_DISCOUNT_RATE).setScale(2, RoundingMode.HALF_UP);
        }

        BigDecimal totalDiscount = couponDiscount.add(pixDiscount);
        ShippingOptionDto shippingOpt = shippingService.resolveOptionForState(
                req.shippingOptionId(), req.shippingAddress().state()
        );
        boolean freePac = subtotal.compareTo(ShippingService.FREE_SHIPPING_THRESHOLD) >= 0
                && shippingOpt.id().toLowerCase(Locale.ROOT).contains("pac");
        BigDecimal effectiveShipping = freePac ? BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP) : shippingOpt.price();

        BigDecimal total = subtotal.add(effectiveShipping).subtract(totalDiscount).max(BigDecimal.ZERO);

        int randomNum = ThreadLocalRandom.current().nextInt(100000, 999999);
        String orderNumber = "LOM-" + randomNum;
        String trackingCode = "LOM-BR-" + randomNum + "BR";
        Instant now = Instant.now();
        Instant estimatedDelivery = now.plus(Math.max(2, shippingOpt.estimatedDays()), ChronoUnit.DAYS);
        String pixPayload = buildPixPayload(orderNumber, total);

        Order order = new Order();
        order.setOrderNumber(orderNumber);
        order.setTrackingCode(trackingCode);
        order.setUserId(authenticatedUserId);
        order.setCustomerName(req.customer().name().trim());
        order.setCustomerEmail(req.customer().email().trim().toLowerCase(Locale.ROOT));
        order.setCustomerPhone(req.customer().phone().trim());
        order.setCustomerCpf(req.customer().cpf().trim());
        order.setShipCep(req.shippingAddress().cep().trim());
        order.setShipStreet(req.shippingAddress().street().trim());
        order.setShipNumber(req.shippingAddress().number().trim());
        order.setShipComplement(req.shippingAddress().complement() != null ? req.shippingAddress().complement().trim() : null);
        order.setShipNeighborhood(req.shippingAddress().neighborhood().trim());
        order.setShipCity(req.shippingAddress().city().trim());
        order.setShipState(req.shippingAddress().state().trim().toUpperCase(Locale.ROOT));
        order.setShippingOptionId(shippingOpt.id());
        order.setShippingOptionName(shippingOpt.name());
        order.setShippingCarrier(shippingOpt.carrier());
        order.setShippingEstimatedDays(shippingOpt.estimatedDays());
        order.setShippingFragileProtected(shippingOpt.isFragileProtected());
        order.setPaymentMethod(req.paymentMethod());
        order.setSubtotal(subtotal.setScale(2, RoundingMode.HALF_UP));
        order.setShippingTotal(effectiveShipping);
        order.setCouponCode(appliedCouponCode);
        order.setCouponDiscount(couponDiscount);
        order.setPixDiscount(pixDiscount);
        order.setDiscount(totalDiscount);
        order.setTotal(total);
        order.setStatus(req.paymentMethod() == PaymentMethod.BOLETO ? OrderStatus.PENDING : OrderStatus.PAID);
        order.setQrCodePix(pixPayload);
        order.setCreatedAt(now);
        order.setEstimatedDeliveryDate(estimatedDelivery);

        order = orderRepository.save(order);

        for (OrderItem oi : orderItems) {
            oi.setOrder(order);
        }
        orderItems = orderItemRepository.saveAll(orderItems);

        OrderPayment payment = createSimulatedPayment(order, req.paymentDetails(), pixPayload, randomNum);
        payment = orderPaymentRepository.save(payment);

        List<OrderTrackingEvent> events = createInitialTrackingEvents(order, orderItems, now, estimatedDelivery);
        events = trackingEventRepository.saveAll(events);

        List<BottleCertificate> certificates = createCertificates(order, orderItems, now, randomNum);
        certificates = certificateRepository.saveAll(certificates);

        if (authenticatedUserId != null) {
            unlockBadgesForUser(authenticatedUserId);
        }

        return mapper.toOrderResponse(order, orderItems, payment, events, certificates);
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> getMyOrders(String userId) {
        List<Order> orders = orderRepository.findByUserIdOrderByCreatedAtDesc(userId);
        return hydrateOrders(orders);
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> getAllAdmin() {
        List<Order> orders = orderRepository.findAllByOrderByCreatedAtDesc();
        return hydrateOrders(orders);
    }

    @Transactional(readOnly = true)
    public OrderResponse getOrderByIdForUser(String orderId, String userId, boolean isAdmin) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new NotFoundException("Pedido não encontrado: " + orderId));
        if (!isAdmin && (order.getUserId() == null || !order.getUserId().equals(userId))) {
            throw new ForbiddenException("Você não tem permissão para visualizar este pedido.");
        }
        return hydrateSingle(order);
    }

    @Transactional(readOnly = true)
    public OrderResponse getByTrackingCode(String code) {
        Order order = orderRepository.findByTrackingCodeOrOrderNumber(code.trim())
                .orElseThrow(() -> new NotFoundException("Código de rastreamento ou pedido não localizado: " + code));
        return hydrateSingle(order);
    }

    @Transactional
    public OrderResponse updateStatus(String orderId, OrderStatus newStatus) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new NotFoundException("Pedido não encontrado: " + orderId));
        order.setStatus(newStatus);
        if (newStatus == OrderStatus.PAID) {
            orderPaymentRepository.findByOrderId(orderId).ifPresent(p -> {
                p.setStatus(PaymentStatus.SIMULATED_APPROVED);
                orderPaymentRepository.save(p);
            });
        }
        orderRepository.save(order);
        return hydrateSingle(order);
    }

    @Transactional
    public OrderResponse advanceTracking(String orderId, AdvanceTrackingRequest req) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new NotFoundException("Pedido não encontrado: " + orderId));
        List<OrderTrackingEvent> events = trackingEventRepository.findByOrderIdOrderByStepOrderAsc(orderId);
        if (events.isEmpty()) {
            throw new BusinessException("Este pedido não possui eventos de rastreamento.");
        }

        int currentIdx = -1;
        for (int i = 0; i < events.size(); i++) {
            if (events.get(i).isCurrent()) {
                currentIdx = i;
                break;
            }
        }
        if (currentIdx == -1) {
            currentIdx = 0;
        }

        DateTimeFormatter tsFmt = DateTimeFormatter.ofPattern("dd/MM/yyyy 'às' HH:mm").withZone(BR_ZONE);
        String nowStr = tsFmt.format(Instant.now());

        OrderTrackingEvent current = events.get(currentIdx);
        if (currentIdx == events.size() - 1 && current.isCompleted()) {
            throw new BusinessException("Pedido já foi entregue ao colecionador.");
        }

        current.setCompleted(true);
        current.setCurrent(false);
        current.setTimestamp(nowStr);

        int nextIdx = Math.min(currentIdx + 1, events.size() - 1);
        OrderTrackingEvent next = events.get(nextIdx);
        next.setCurrent(true);
        next.setTimestamp(nowStr);
        if (req != null && req.location() != null && !req.location().isBlank()) {
            next.setLocation(req.location().trim());
        }
        if (req != null && req.customDescription() != null && !req.customDescription().isBlank()) {
            next.setDescription(req.customDescription().trim());
        }
        if (next.getPhase() == TrackingPhase.DELIVERED) {
            next.setCompleted(true);
            order.setStatus(OrderStatus.DELIVERED);
        } else if (next.getPhase() == TrackingPhase.TRANSIT) {
            order.setStatus(OrderStatus.SHIPPED);
        } else {
            order.setStatus(OrderStatus.PREPARING_BOTTLE);
        }

        trackingEventRepository.saveAll(events);
        orderRepository.save(order);
        return hydrateSingle(order);
    }

    private OrderPayment createSimulatedPayment(
            Order order,
            PaymentDetailsRequest details,
            String pixPayload,
            int randomNum
    ) {
        OrderPayment payment = new OrderPayment();
        payment.setOrder(order);
        payment.setMethod(order.getPaymentMethod());
        payment.setStatus(order.getPaymentMethod() == PaymentMethod.BOLETO
                ? PaymentStatus.SIMULATED_PENDING
                : PaymentStatus.SIMULATED_APPROVED);

        if (order.getPaymentMethod() == PaymentMethod.CREDIT_CARD) {
            String rawLast4 = (details != null && details.cardLast4() != null)
                    ? details.cardLast4().replaceAll("\\D", "")
                    : "";
            String last4 = rawLast4.length() >= 4 ? rawLast4.substring(rawLast4.length() - 4) : "0000";
            String brand = (details != null && details.cardBrand() != null && !details.cardBrand().isBlank())
                    ? details.cardBrand().trim()
                    : "Visa";
            int installments = (details != null && details.installments() != null)
                    ? Math.max(1, Math.min(6, details.installments()))
                    : 1;
            payment.setCardBrand(brand);
            payment.setCardLast4(last4);
            payment.setInstallments(installments);
        } else {
            payment.setInstallments(1);
        }

        String authProtocol = (details != null && details.authProtocol() != null && !details.authProtocol().isBlank())
                ? details.authProtocol().trim()
                : "AUTH-3DS-" + randomNum + "-BR";
        payment.setAuthProtocol(authProtocol);
        payment.setIntegrityHash(sha256(order.getOrderNumber() + "|" + order.getTotal() + "|" + order.getCustomerEmail() + "|" + order.getCreatedAt()));
        payment.setPixCode(pixPayload);
        if (order.getPaymentMethod() == PaymentMethod.BOLETO) {
            payment.setBoletoBarcode("23793.38128 60083.013529 88000.063308 1 " + (90000000000L + randomNum));
        }
        return payment;
    }

    private List<OrderTrackingEvent> createInitialTrackingEvents(
            Order order,
            List<OrderItem> items,
            Instant now,
            Instant estimatedDelivery
    ) {
        Product first = items.get(0).getProduct();
        DateTimeFormatter dayFmt = DateTimeFormatter.ofPattern("dd/MM/yyyy").withZone(BR_ZONE);
        String today = dayFmt.format(now);
        String deliveryStr = dayFmt.format(estimatedDelivery);

        return List.of(
                buildEvent(order, 1, TrackingPhase.WATER_COLLECTION, "Coleta nas Coordenadas Naturais",
                        "Amostra de " + first.getVolume() + " arquivada nas coordenadas de " + first.getBeachName() + ".",
                        first.getCity() + ", " + first.getUf(), first.getLat(), first.getLng(), today + " às 08:00", true, false),
                buildEvent(order, 2, TrackingPhase.PURIFICATION_BOTTLING, "Microfiltragem & Preservação Mineral",
                        "Processo biológico que preserva os minerais marinhos e a cor natural da água.",
                        "Ateliê Costeiro Leve o Mar", null, null, today + " às 11:30", true, false),
                buildEvent(order, 3, TrackingPhase.SEALING_CALLIGRAPHY, "Caligrafia Afetiva & Lacre Naval",
                        "Gravação da dedicatória personalizada e selagem hermética da rolha de cortiça.",
                        "Ateliê Costeiro Leve o Mar", null, null, today + " às 14:15", false, true),
                buildEvent(order, 4, TrackingPhase.SECURE_PACKAGING, "Embalagem Antichoque & Certificação",
                        "Acondicionamento no berço de papel colmeia marinho com seguro ativado.",
                        "Centro de Expedição Costeira", null, null, "Pendente", false, false),
                buildEvent(order, 5, TrackingPhase.TRANSIT, "Em Rota para o Destino",
                        "Carga frágil com monitoramento térmico sob os cuidados da transportadora.",
                        order.getShippingCarrier(), null, null, "Previsão: " + order.getShippingEstimatedDays() + " dias úteis", false, false),
                buildEvent(order, 6, TrackingPhase.DELIVERED, "Chegada ao Seu Porto",
                        "Entrega final ao colecionador em " + order.getShipCity() + " - " + order.getShipState() + ".",
                        order.getShipCity() + " - " + order.getShipState(), null, null, "Previsão: " + deliveryStr, false, false)
        );
    }

    private OrderTrackingEvent buildEvent(
            Order order, int stepOrder, TrackingPhase phase, String title, String description,
            String location, Double lat, Double lng, String timestamp, boolean completed, boolean current
    ) {
        OrderTrackingEvent ev = new OrderTrackingEvent();
        ev.setOrder(order);
        ev.setStepOrder(stepOrder);
        ev.setPhase(phase);
        ev.setTitle(title);
        ev.setDescription(description);
        ev.setLocation(location);
        ev.setLat(lat);
        ev.setLng(lng);
        ev.setTimestamp(timestamp);
        ev.setCompleted(completed);
        ev.setCurrent(current);
        return ev;
    }

    private List<BottleCertificate> createCertificates(Order order, List<OrderItem> items, Instant now, int num) {
        DateTimeFormatter longFmt = DateTimeFormatter.ofPattern("dd 'de' MMMM 'de' yyyy", new Locale("pt", "BR")).withZone(BR_ZONE);
        DateTimeFormatter yearFmt = DateTimeFormatter.ofPattern("yyyy").withZone(BR_ZONE);
        String collectionDate = longFmt.format(now);
        String year = yearFmt.format(now);

        List<BottleCertificate> list = new ArrayList<>();
        int idx = 0;
        for (OrderItem item : items) {
            Product p = item.getProduct();
            if (p.getProductType() != ProductType.BOTTLE) continue;
            BottleCertificate cert = new BottleCertificate();
            cert.setOrder(order);
            cert.setCertificateNumber("CERT-" + year + "-" + p.getUf() + "-" + (num + idx));
            cert.setBeachName(p.getBeachName());
            cert.setState(p.getState());
            cert.setLat(p.getLat());
            cert.setLng(p.getLng());
            cert.setCollectionDate(collectionDate);
            cert.setBatchNumber("LOTE-" + year + "/" + p.getUf() + "-" + String.format("%02d", idx + 1));
            cert.setWaterTone(p.getWaterType());
            cert.setTideCondition("Maré Baixa 0.3m (Lua Nova)");
            cert.setDedicationText(item.getDedicationText());
            cert.setCuratorSignature("Curadoria Oceanográfica Leve o Mar");
            list.add(cert);
            idx++;
        }
        return list;
    }

    private void unlockBadgesForUser(String userId) {
        User user = userRepository.findById(userId).orElse(null);
        if (user == null) return;
        List<Order> userOrders = orderRepository.findByUserIdOrderByCreatedAtDesc(userId);
        List<String> orderIds = userOrders.stream().map(Order::getId).toList();
        if (orderIds.isEmpty()) return;

        List<Product> collectedBottles = orderItemRepository.findByOrderIdIn(orderIds).stream()
                .map(OrderItem::getProduct)
                .filter(p -> p.getProductType() == ProductType.BOTTLE)
                .toList();
        if (collectedBottles.isEmpty()) return;

        String today = LocalDate.now(BR_ZONE).format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));

        grantBadgeIfMissing(user, "FIRST_BOTTLE", "Primeira Garrafa",
                "Iniciou a jornada arquivando as águas do litoral brasileiro.", "TIME_COLLECTOR", today);

        if (collectedBottles.stream().anyMatch(p -> p.getWaterType().contains("Piscinas") || p.getWaterType().contains("Cristalino"))) {
            grantBadgeIfMissing(user, "CRYSTAL_WATERS", "Mares Cristalinos",
                    "Colecionou águas de piscinas naturais e santuários ecológicos.", "WATER_TYPES", today);
        }

        long northeastStates = collectedBottles.stream()
                .filter(p -> "Nordeste".equalsIgnoreCase(p.getRegion()))
                .map(Product::getUf)
                .distinct()
                .count();
        if (northeastStates >= 2) {
            grantBadgeIfMissing(user, "NORTHEAST_EXPLORER", "Explorador do Nordeste",
                    "Garrafas colecionadas em mais de um estado nordestino.", "REGIONS", today);
        }

        long distinctBeaches = collectedBottles.stream().map(Product::getId).distinct().count();
        if (distinctBeaches >= 5) {
            grantBadgeIfMissing(user, "COAST_GUARDIAN", "Guardião da Costa",
                    "Colecionou cinco ou mais destinos preservados do litoral.", "TIME_COLLECTOR", today);
        }
    }

    private void grantBadgeIfMissing(User user, String code, String title, String description, String category, String date) {
        if (!badgeRepository.existsByUserIdAndCode(user.getId(), code)) {
            UserBadge badge = new UserBadge();
            badge.setUser(user);
            badge.setCode(code);
            badge.setTitle(title);
            badge.setDescription(description);
            badge.setCategory(category);
            badge.setUnlockedAt(date);
            badgeRepository.save(badge);
        }
    }

    private OrderResponse hydrateSingle(Order order) {
        return mapper.toOrderResponse(
                order,
                orderItemRepository.findByOrderIdOrderByAddedAtAsc(order.getId()),
                orderPaymentRepository.findByOrderId(order.getId()).orElse(null),
                trackingEventRepository.findByOrderIdOrderByStepOrderAsc(order.getId()),
                certificateRepository.findByOrderId(order.getId())
        );
    }

    private List<OrderResponse> hydrateOrders(List<Order> orders) {
        if (orders.isEmpty()) return List.of();
        List<String> ids = orders.stream().map(Order::getId).toList();

        Map<String, List<OrderItem>> itemsMap = new HashMap<>();
        orderItemRepository.findByOrderIdIn(ids).forEach(i -> itemsMap.computeIfAbsent(i.getOrder().getId(), k -> new ArrayList<>()).add(i));

        Map<String, OrderPayment> paymentMap = new HashMap<>();
        orderPaymentRepository.findByOrderIdIn(ids).forEach(p -> paymentMap.put(p.getOrder().getId(), p));

        Map<String, List<OrderTrackingEvent>> eventsMap = new HashMap<>();
        trackingEventRepository.findByOrderIdInOrderByStepOrderAsc(ids).forEach(e -> eventsMap.computeIfAbsent(e.getOrder().getId(), k -> new ArrayList<>()).add(e));

        Map<String, List<BottleCertificate>> certsMap = new HashMap<>();
        certificateRepository.findByOrderIdIn(ids).forEach(c -> certsMap.computeIfAbsent(c.getOrder().getId(), k -> new ArrayList<>()).add(c));

        return orders.stream().map(o -> mapper.toOrderResponse(
                o,
                itemsMap.getOrDefault(o.getId(), List.of()),
                paymentMap.get(o.getId()),
                eventsMap.getOrDefault(o.getId(), List.of()),
                certsMap.getOrDefault(o.getId(), List.of())
        )).toList();
    }

    private String buildPixPayload(String orderNumber, BigDecimal total) {
        String amountStr = total.setScale(2, RoundingMode.HALF_UP).toPlainString();
        return "00020126360014BR.GOV.BCB.PIX0114+557199812345652040000530398654"
                + String.format("%02d", amountStr.length()) + amountStr
                + "5802BR5910LEVE O MAR6008SALVADOR62140510" + orderNumber + "6304ABCD";
    }

    private String sha256(String value) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest(value.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : digest) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (Exception ex) {
            return UUID.randomUUID().toString().replace("-", "");
        }
    }
}
