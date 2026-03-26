package com.campuscycle.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class ActivityCommentDTO {
    private Long id;
    private Long activityId;
    private Long userId;
    private String username;
    private String userAvatar;
    private String content;
    private Integer likeCount;
    private Boolean isLiked;
    private LocalDateTime createTime;
}