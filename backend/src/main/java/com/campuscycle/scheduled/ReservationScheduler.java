package com.campuscycle.scheduled;

import com.campuscycle.service.ReservationService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 预订定时任务
 */
@Slf4j
@Component
public class ReservationScheduler {
    
    @Autowired
    private ReservationService reservationService;
    
    /**
     * 每小时检查并释放过期预订
     * cron表达式：秒 分 时 日 月 周
     */
    @Scheduled(cron = "0 0 * * * ?")
    public void releaseExpiredReservations() {
        log.info("开始执行过期预订释放任务...");
        try {
            reservationService.releaseExpiredReservations();
            log.info("过期预订释放任务执行完成");
        } catch (Exception e) {
            log.error("过期预订释放任务执行失败: {}", e.getMessage(), e);
        }
    }
}
