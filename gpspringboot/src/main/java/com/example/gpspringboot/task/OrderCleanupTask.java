package com.example.gpspringboot.task;

import com.example.gpspringboot.model.Order;
import com.example.gpspringboot.repository.BookRepository;
import com.example.gpspringboot.repository.OrderRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.List;

@Component
public class OrderCleanupTask {

    @Autowired private OrderRepository orderRepository;
    @Autowired private BookRepository bookRepository;

    // 每隔60秒自动全盘扫描一次，如果发现超过24小时未支付的订单（Status=4），自动释放库存并删除！
    @Scheduled(fixedRate = 60000)
    public void cleanupExpiredOrders() {
        List<Order> expiredOrders = orderRepository.findByStatusAndExpireTimeBefore(4, new Date());
        for (Order o : expiredOrders) {
            // 恢复被锁定的库存和销量
            bookRepository.findById(o.getBookId()).ifPresent(b -> {
                b.setStock(b.getStock() + o.getQuantity());
                b.setSales(b.getSales() - o.getQuantity());
                bookRepository.save(b);
            });
            // 删除无效待支付订单
            orderRepository.delete(o);
        }
    }
}