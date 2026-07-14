package com.example.gpspringboot.controller;

import com.example.gpspringboot.model.Order;
import com.example.gpspringboot.model.Book;
import com.example.gpspringboot.model.User;
import com.example.gpspringboot.repository.OrderRepository;
import com.example.gpspringboot.repository.BookRepository;
import com.example.gpspringboot.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    @Autowired private OrderRepository orderRepository;
    @Autowired private BookRepository bookRepository;
    @Autowired private UserRepository userRepository; // 引入用户库

    @Scheduled(fixedRate = 60000)
    public void cleanupExpiredOrders() {
        List<Order> expiredOrders = orderRepository.findByStatusAndExpireTimeBefore(4, new Date());
        for (Order o : expiredOrders) {
            bookRepository.findById(o.getBookId()).ifPresent(b -> {
                b.setStock(b.getStock() + o.getQuantity());
                b.setSales(b.getSales() - o.getQuantity());
                bookRepository.save(b);
            });
            orderRepository.delete(o);
        }
    }

    @PostMapping("/create")
    public Map<String, Object> createOrder(@RequestBody Order order) {
        // 【核心防御】：结算时检查卖家是否被封禁
        Optional<User> merchantOpt = userRepository.findById(order.getMerchantId());
        if (merchantOpt.isPresent() && merchantOpt.get().getStatus() == 0) {
            return Map.of("success", false, "message", "该商家已被暂时封禁，无法购买其商品！");
        }

        int qty = order.getQuantity() != null ? order.getQuantity() : 1;
        Optional<Book> bookOpt = bookRepository.findById(order.getBookId());

        if (bookOpt.isPresent()) {
            Book book = bookOpt.get();
            if (book.getStock() >= qty) {
                book.setStock(book.getStock() - qty);
                book.setSales(book.getSales() + qty);
                bookRepository.save(book);
            } else {
                return Map.of("success", false, "message", "库存不足");
            }
        }

        order.setOrderNo("ORD" + System.currentTimeMillis());
        order.setStatus(4);
        order.setExpireTime(new Date(System.currentTimeMillis() + 86400000L));

        orderRepository.save(order);
        return Map.of("success", true, "message", "订单已生成，请在24小时内支付！", "orderId", order.getId());
    }

    @PostMapping("/pay")
    public Map<String, Object> payOrder(@RequestBody Map<String, List<Long>> request) {
        List<Long> orderIds = request.get("orderIds");
        if(orderIds != null) {
            for(Long id : orderIds) {
                orderRepository.findById(id).ifPresent(o -> {
                    if(o.getStatus() == 4) {
                        o.setStatus(0);
                        orderRepository.save(o);
                    }
                });
            }
        }
        return Map.of("success", true);
    }

    @GetMapping("/user/{userId}")
    public List<Order> getUserOrders(@PathVariable Long userId) { return orderRepository.findByUserId(userId); }

    @GetMapping("/merchant/{merchantId}")
    public List<Order> getMerchantOrders(@PathVariable Long merchantId) { return orderRepository.findByMerchantId(merchantId); }

    @PostMapping("/ship")
    public Map<String, Object> shipOrder(@RequestBody Map<String, Object> request) {
        Long orderId = Long.parseLong(request.get("orderId").toString());
        String courier = request.get("courierCompany").toString();
        String tracking = request.get("trackingNumber").toString();

        Optional<Order> orderOpt = orderRepository.findById(orderId);
        if (orderOpt.isPresent()) {
            Order order = orderOpt.get();
            order.setStatus(1);
            order.setCourierCompany(courier);
            order.setTrackingNumber(tracking);
            orderRepository.save(order);
            return Map.of("success", true, "message", "发货成功！物流信息已更新。");
        }
        return Map.of("success", false, "message", "订单不存在");
    }

    @PostMapping("/receive")
    public Map<String, Object> receiveOrder(@RequestBody Map<String, Long> request) {
        Optional<Order> orderOpt = orderRepository.findById(request.get("orderId"));
        if (orderOpt.isPresent()) {
            Order order = orderOpt.get();
            order.setStatus(2);
            orderRepository.save(order);
            return Map.of("success", true, "message", "收货成功！");
        }
        return Map.of("success", false, "message", "订单不存在");
    }
}