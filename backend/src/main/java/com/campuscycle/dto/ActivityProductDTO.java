package com.campuscycle.dto;

import lombok.Data;

@Data
public class ActivityProductDTO {
    private Long id;
    private Long activityId;
    private Long productId;
    private String productName;
    private String productImage;
    private Double discount;
    private Double originalPrice;
    private Double activityPrice;
    private Integer stock;
    private Integer sortOrder;
}