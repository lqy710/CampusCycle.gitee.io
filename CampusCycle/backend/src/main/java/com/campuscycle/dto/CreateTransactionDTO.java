package com.campuscycle.dto;

import lombok.Data;

/**
 * 创建交易请求DTO
 */
@Data
public class CreateTransactionDTO {
    
    /**
     * 商品ID
     */
    private Long productId;
    
    /**
     * 商品价格
     */
    private Double price;
    
    /**
     * 交易方式：1-当面交易，2-快递配送
     */
    private Integer deliveryMethod;
    
    /**
     * 交易地点/地址
     */
    private String deliveryAddress;
    
    /**
     * 备注信息
     */
    private String remark;
}
