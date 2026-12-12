package com.portfolio.orders;

import com.portfolio.entity.MarketplaceOrder;
import com.portfolio.entity.OrderDelivery;
import com.portfolio.entity.OrderEvent;
import com.portfolio.entity.OrderItem;
import com.portfolio.entity.ServiceListing;
import com.portfolio.entity.ServicePackage;
import com.portfolio.entity.User;
import com.portfolio.repository.MarketplaceOrderRepository;
import com.portfolio.repository.OrderDeliveryRepository;
import com.portfolio.repository.OrderEventRepository;
import com.portfolio.repository.OrderItemRepository;
import com.portfolio.repository.ServiceListingRepository;
import com.portfolio.repository.ServicePackageRepository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class OrderService {
    private final MarketplaceOrderRepository orders;
    private final OrderItemRepository items;
    private final OrderEventRepository events;
    private final OrderDeliveryRepository deliveries;
    private final ServiceListingRepository services;
    private final ServicePackageRepository packages;

    public OrderService(MarketplaceOrderRepository orders, OrderItemRepository items,
                        OrderEventRepository events, OrderDeliveryRepository deliveries,
                        ServiceListingRepository services, ServicePackageRepository packages) {
        this.orders=orders; this.items=items; this.events=events; this.deliveries=deliveries;
        this.services=services; this.packages=packages;
    }

    @Transactional
    public OrderView create(User buyer, CreateOrderRequest request) {
        ServiceListing service = services.findByIdAndStatus(request.getServiceId(), ServiceListing.Status.ACTIVE)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Dịch vụ không còn mở"));
        if (service.getSeller().getId().equals(buyer.getId())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Bạn không thể đặt dịch vụ của chính mình");
        }
        ServicePackage servicePackage = packages.findByIdAndService_IdAndActiveTrue(request.getPackageId(), service.getId())
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Gói dịch vụ không hợp lệ"));
        LocalDateTime now = LocalDateTime.now();
        MarketplaceOrder order = new MarketplaceOrder(orderNumber(), buyer, service.getSeller(), servicePackage.getPrice(),
            request.getRequirements().trim(), now, now.plusDays(servicePackage.getDeliveryDays()));
        MarketplaceOrder saved = orders.save(order);
        items.save(new OrderItem(saved, service, servicePackage));
        events.save(new OrderEvent(saved, buyer, null, MarketplaceOrder.Status.PENDING.name(), "Khách tạo đơn"));
        return view(saved);
    }

    @Transactional(readOnly = true)
    public List<OrderView> mine(User user) {
        return orders.findByBuyer_IdOrSeller_IdOrderByCreatedAtDesc(user.getId(), user.getId()).stream().map(this::view).toList();
    }

    @Transactional(readOnly = true)
    public OrderView get(Long id, User user) { return view(visibleOrder(id, user)); }

    @Transactional
    public OrderView accept(Long id, User user) { return transition(id,user,MarketplaceOrder.Status.PENDING,MarketplaceOrder.Status.ACCEPTED,"Người bán nhận đơn",true); }
    @Transactional
    public OrderView start(Long id, User user) { return transition(id,user,MarketplaceOrder.Status.ACCEPTED,MarketplaceOrder.Status.IN_PROGRESS,"Bắt đầu thực hiện",true); }
    @Transactional
    public OrderView complete(Long id, User user) {
        MarketplaceOrder order=visibleOrder(id,user);
        requireBuyer(order,user);
        requireStatus(order,MarketplaceOrder.Status.DELIVERED);
        change(order,user,MarketplaceOrder.Status.COMPLETED,"Khách xác nhận hoàn tất");
        order.setCompletedAt(LocalDateTime.now());
        return view(orders.save(order));
    }
    @Transactional
    public OrderView cancel(Long id, User user) {
        MarketplaceOrder order=visibleOrder(id,user);
        requireStatus(order,MarketplaceOrder.Status.PENDING);
        change(order,user,MarketplaceOrder.Status.CANCELLED,"Đơn bị hủy trước khi bắt đầu");
        return view(orders.save(order));
    }
    @Transactional
    public OrderView requestRevision(Long id, User user, OrderActionRequest request) {
        MarketplaceOrder order=visibleOrder(id,user);
        requireBuyer(order,user);
        requireStatus(order,MarketplaceOrder.Status.DELIVERED);
        int deliveryCount=deliveries.findByOrder_IdOrderByCreatedAtAsc(id).size();
        int revisionLimit=items.findByOrder_Id(id).stream().findFirst().map(OrderItem::getRevisionLimitSnapshot).orElse(0);
        if (Math.max(0,deliveryCount-1)>=revisionLimit) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,"Đơn đã dùng hết số lần chỉnh sửa của gói");
        }
        change(order,user,MarketplaceOrder.Status.REVISION_REQUESTED,request.getMessage().trim());
        return view(orders.save(order));
    }
    @Transactional
    public OrderView deliver(Long id, User user, OrderActionRequest request) {
        MarketplaceOrder order=visibleOrder(id,user);
        requireSeller(order,user);
        if (order.getStatus()!=MarketplaceOrder.Status.IN_PROGRESS && order.getStatus()!=MarketplaceOrder.Status.REVISION_REQUESTED) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,"Đơn chưa ở trạng thái có thể giao");
        }
        List<OrderDelivery> previous=deliveries.findByOrder_IdOrderByCreatedAtAsc(id);
        deliveries.save(new OrderDelivery(order,user,request.getMessage().trim(),previous.size()+1));
        change(order,user,MarketplaceOrder.Status.DELIVERED,"Người bán gửi bản giao hàng");
        return view(orders.save(order));
    }

    private OrderView transition(Long id, User user, MarketplaceOrder.Status from,
                                 MarketplaceOrder.Status to, String note, boolean sellerOnly) {
        MarketplaceOrder order=visibleOrder(id,user);
        if (sellerOnly) requireSeller(order,user);
        requireStatus(order,from);
        change(order,user,to,note);
        return view(orders.save(order));
    }
    private void change(MarketplaceOrder order, User actor, MarketplaceOrder.Status next, String note) {
        String previous=order.getStatus().name();
        order.setStatus(next);
        events.save(new OrderEvent(order,actor,previous,next.name(),note));
    }
    private MarketplaceOrder visibleOrder(Long id, User user) {
        return orders.findVisibleToUser(id,user.getId())
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,"Không tìm thấy đơn hàng"));
    }
    private void requireBuyer(MarketplaceOrder order, User user) {
        if (!order.getBuyer().getId().equals(user.getId())) throw new ResponseStatusException(HttpStatus.FORBIDDEN,"Chỉ khách đặt đơn mới được thao tác này");
    }
    private void requireSeller(MarketplaceOrder order, User user) {
        if (!order.getSeller().getId().equals(user.getId())) throw new ResponseStatusException(HttpStatus.FORBIDDEN,"Chỉ người bán nhận đơn mới được thao tác này");
    }
    private void requireStatus(MarketplaceOrder order, MarketplaceOrder.Status expected) {
        if (order.getStatus()!=expected) throw new ResponseStatusException(HttpStatus.CONFLICT,"Trạng thái đơn không phù hợp thao tác");
    }
    private String orderNumber() { return "ORD-"+UUID.randomUUID().toString().replace("-","").substring(0,20).toUpperCase(); }

    private OrderView view(MarketplaceOrder order) {
        List<OrderItem> orderItems=items.findByOrder_Id(order.getId());
        OrderLineView line=orderItems.isEmpty()?null:orderItems.stream().findFirst()
            .map(item->new OrderLineView(item.getServiceTitleSnapshot(),item.getPackageNameSnapshot(),item.getUnitPrice(),item.getDeliveryDaysSnapshot(),item.getRevisionLimitSnapshot())).orElse(null);
        List<OrderEventView> orderEvents=events.findByOrder_IdOrderByCreatedAtAsc(order.getId()).stream()
            .map(event->new OrderEventView(event.getActorId(),event.getFromStatus(),event.getToStatus(),event.getNote(),event.getCreatedAt())).toList();
        List<DeliveryView> orderDeliveries=deliveries.findByOrder_IdOrderByCreatedAtAsc(order.getId()).stream()
            .map(delivery->new DeliveryView(delivery.getMessage(),delivery.getDeliveryNumber(),delivery.getCreatedAt())).toList();
        return new OrderView(order.getId(),order.getOrderNumber(),order.getBuyer().getId(),order.getBuyer().getFullName(),
            order.getSeller().getId(),order.getSeller().getFullName(),order.getStatus().name(),order.getTotalAmount(),order.getCurrency(),
            order.getBuyerRequirements(),order.getOrderedAt(),order.getDueAt(),order.getCompletedAt(),line,orderEvents,orderDeliveries);
    }
}
