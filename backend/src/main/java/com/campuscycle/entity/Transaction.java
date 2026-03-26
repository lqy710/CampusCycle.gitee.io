package com.campuscycle.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.util.Date;

/**
 * 交易记录实体
 */
@Entity
@Table(name = "t_transaction")
@Data
public class Transaction {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    /**
     * 商品
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;
    
    /**
     * 买家
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "buyer_id", nullable = false)
    private User buyer;
    
    /**
     * 卖家
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "seller_id", nullable = false)
    private User seller;
    
    /**
     * 交易状态：0-待确认，1-进行中，2-已完成，3-已取消
     */
    @Column(name = "status", nullable = false, columnDefinition = "tinyint default 0")
    private Integer status = 0;
    
    /**
     * 商品价格
     */
    @Column(name = "price", nullable = false, columnDefinition = "decimal(10,2)")
    private Double price;
    
    /**
     * 交易方式：1-当面交易，2-快递配送
     */
    @Column(name = "delivery_method", nullable = false, columnDefinition = "tinyint")
    private Integer deliveryMethod;
    
    /**
     * 交易地点/地址
     */
    @Column(name = "delivery_address", nullable = false, length = 255)
    private String deliveryAddress;
    
    /**
     * 备注
     */
    @Column(name = "remark", length = 500)
    private String remark;
    
    /**
     * 交易时间
     */
    @Column(name = "transaction_time")
    private Date transactionTime;
    
    /**
     * 创建时间
     */
    @Column(name = "created_at", nullable = false, updatable = false)
    private Date createdAt;
    
    /**
     * 更新时间
     */
    @Column(name = "updated_at", nullable = false)
    private Date updatedAt;
    
    @PrePersist
    public void prePersist() {
        Date now = new Date();
        createdAt = now;
        updatedAt = now;
    }
    
    @PreUpdate
    public void preUpdate() {
        updatedAt = new Date();
        // 如果状态更新为已完成，记录交易时间
        if (status == 2 && transactionTime == null) {
            transactionTime = updatedAt;
        }
    }
}