package com.campuscycle.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "activity_product")
public class ActivityProduct {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "activity_id")
    private Long activityId;
    
    @Column(name = "product_id")
    private Long productId;
    
    @Column(name = "discount")
    private Double discount;
    
    @Column(name = "original_price")
    private Double originalPrice;
    
    @Column(name = "activity_price")
    private Double activityPrice;
    
    @Column(name = "stock")
    private Integer stock;
    
    @Column(name = "sort_order")
    private Integer sortOrder;
    
    // 关联关系
    @JsonIgnore
    @ManyToOne
    @JoinColumn(name = "activity_id", insertable = false, updatable = false)
    private Activity activity;
    
    @JsonIgnore
    @ManyToOne
    @JoinColumn(name = "product_id", insertable = false, updatable = false)
    private Product product;
}