package com.example.gpspringboot.model;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "cart_item")
public class CartItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long userId; // 谁的购物车

    @Column(nullable = false)
    private Long bookId; // 加了哪本书

    @Column(nullable = false)
    private String bookTitle; // 书名

    // 【修改点】：这里必须改成 LONGTEXT 才能存得下 Base64 图片！！！
    @Column(columnDefinition = "LONGTEXT")
    private String cover; // 封面图

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price; // 加入时的单价

    @Column(nullable = false)
    private Integer quantity = 1; // 购买数量

    @Column(nullable = false)
    private Long merchantId; // 卖家的ID (结算生成订单时需要)

    // --- Getters 和 Setters ---
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public Long getBookId() { return bookId; }
    public void setBookId(Long bookId) { this.bookId = bookId; }
    public String getBookTitle() { return bookTitle; }
    public void setBookTitle(String bookTitle) { this.bookTitle = bookTitle; }
    public String getCover() { return cover; }
    public void setCover(String cover) { this.cover = cover; }
    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }
    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }
    public Long getMerchantId() { return merchantId; }
    public void setMerchantId(Long merchantId) { this.merchantId = merchantId; }
}