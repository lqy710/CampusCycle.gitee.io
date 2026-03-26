package com.campuscycle.dto;

import lombok.Data;

@Data
public class ActivityStatisticsDTO {
    private Integer totalActivities;
    private Integer ongoingActivities;
    private Integer upcomingActivities;
    private Integer endedActivities;
    private Integer totalParticipants;
    private Integer totalViews;
    private Integer totalShares;
    private Integer totalComments;
    private Double totalTransactionAmount;
    private Double growthRate;
}