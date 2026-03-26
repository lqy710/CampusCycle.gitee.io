package com.campuscycle.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class ActivityDTO {
    private Long id;
    private String name;
    private String type;
    private String status;
    
    private String startTime;
    private String endTime;
    
    private String description;
    private String posterUrl;
    private String rules;
    private String location;
    private Long creatorId;
    private Integer participantCount;
    private Integer viewCount;
    private Integer shareCount;
    private Integer likeCount;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;
}
