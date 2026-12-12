package com.portfolio.orders;

import com.portfolio.entity.User;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/orders")
public class OrderController {
    private final OrderService orderService;
    public OrderController(OrderService orderService) { this.orderService=orderService; }

    @GetMapping("/mine")
    public List<OrderView> mine(@AuthenticationPrincipal User user) { return orderService.mine(user); }
    @GetMapping("/{id}")
    public OrderView get(@PathVariable Long id,@AuthenticationPrincipal User user) { return orderService.get(id,user); }
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OrderView create(@AuthenticationPrincipal User buyer,@Valid @RequestBody CreateOrderRequest request) {
        return orderService.create(buyer,request);
    }
    @PostMapping("/{id}/accept")
    public OrderView accept(@PathVariable Long id,@AuthenticationPrincipal User user) { return orderService.accept(id,user); }
    @PostMapping("/{id}/start")
    public OrderView start(@PathVariable Long id,@AuthenticationPrincipal User user) { return orderService.start(id,user); }
    @PostMapping("/{id}/deliver")
    public OrderView deliver(@PathVariable Long id,@AuthenticationPrincipal User user,@Valid @RequestBody OrderActionRequest request) {
        return orderService.deliver(id,user,request);
    }
    @PostMapping("/{id}/revision")
    public OrderView revision(@PathVariable Long id,@AuthenticationPrincipal User user,@Valid @RequestBody OrderActionRequest request) {
        return orderService.requestRevision(id,user,request);
    }
    @PostMapping("/{id}/complete")
    public OrderView complete(@PathVariable Long id,@AuthenticationPrincipal User user) { return orderService.complete(id,user); }
    @PostMapping("/{id}/cancel")
    public OrderView cancel(@PathVariable Long id,@AuthenticationPrincipal User user) { return orderService.cancel(id,user); }
}
