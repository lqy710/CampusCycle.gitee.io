package com.campuscycle.dto;

import lombok.Data;
import java.time.LocalDate;

@Data
public class ActivityDataDTO {
    private Long id;
    private Long activityId;
    private LocalDate date;
    private Integer participateCount;
    private Integer viewCount;
    private Integer shareCount;
    private Integer transactionCount;
    private Double transactionAmount;
}