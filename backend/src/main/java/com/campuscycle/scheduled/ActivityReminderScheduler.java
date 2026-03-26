package com.campuscycle.scheduled;

import com.campuscycle.entity.Activity;
import com.campuscycle.entity.ActivityParticipation;
import com.campuscycle.entity.ActivityReminder;
import com.campuscycle.repository.ActivityParticipationRepository;
import com.campuscycle.repository.ActivityReminderRepository;
import com.campuscycle.repository.ActivityRepository;
import com.campuscycle.service.NotificationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Component
public class ActivityReminderScheduler {

    private static final Logger logger = LoggerFactory.getLogger(ActivityReminderScheduler.class);
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    @Autowired
    private ActivityRepository activityRepository;

    @Autowired
    private ActivityParticipationRepository participationRepository;

    @Autowired
    private ActivityReminderRepository reminderRepository;

    @Autowired
    private NotificationService notificationService;

    @Scheduled(cron = "0 0 * * * ?")
    @Transactional
    public void sendActivityReminders() {
        logger.info("开始执行活动提醒定时任务...");
        LocalDateTime now = LocalDateTime.now();
        
        sendRemindersForTimeWindow(now, 24, "24h");
        sendRemindersForTimeWindow(now, 12, "12h");
        
        logger.info("活动提醒定时任务执行完成");
    }

    @Transactional
    public void sendTestReminders() {
        logger.info("开始执行测试活动提醒...");
        LocalDateTime now = LocalDateTime.now();
        
        List<Activity> activities = activityRepository.findUpcomingActivities(now);
        logger.info("找到{}个即将开始的活动", activities.size());
        
        for (Activity activity : activities) {
            if (activity.getStartTime() == null) continue;
            
            long hoursUntilStart = java.time.Duration.between(now, activity.getStartTime()).toHours();
            logger.info("活动「{}」开始时间{}, 距今{}小时", activity.getName(), activity.getStartTime(), hoursUntilStart);
            
            String reminderType = "test_" + hoursUntilStart + "h";
            
            List<ActivityParticipation> participations = participationRepository.findByActivityId(activity.getId());
            logger.info("活动「{}」有{}个参与者", activity.getName(), participations.size());
            
            for (ActivityParticipation participation : participations) {
                if (!"participated".equals(participation.getStatus())) continue;
                
                if (reminderRepository.existsByActivityIdAndUserIdAndReminderType(
                        activity.getId(), participation.getUserId(), reminderType)) {
                    logger.info("已发送过提醒: 用户ID={}, 活动ID={}, 类型={}", participation.getUserId(), activity.getId(), reminderType);
                    continue;
                }
                
                sendReminder(activity, participation.getUserId(), (int)hoursUntilStart, reminderType);
            }
        }
        
        logger.info("测试活动提醒执行完成");
    }

    private void sendRemindersForTimeWindow(LocalDateTime now, int hoursBeforeStart, String reminderType) {
        LocalDateTime windowStart = now.plusHours(hoursBeforeStart).minusMinutes(30);
        LocalDateTime windowEnd = now.plusHours(hoursBeforeStart).plusMinutes(30);
        
        List<Activity> activities = activityRepository.findUpcomingActivities(now);
        
        logger.info("检查{}小时提醒窗口: {} - {}, 找到{}个即将开始的活动", 
            hoursBeforeStart, windowStart, windowEnd, activities.size());
        
        for (Activity activity : activities) {
            if (activity.getStartTime() == null) continue;
            
            if (activity.getStartTime().isAfter(windowStart) && 
                activity.getStartTime().isBefore(windowEnd)) {
                
                logger.info("活动「{}」开始时间{}在{}小时提醒窗口内", 
                    activity.getName(), activity.getStartTime(), hoursBeforeStart);
                sendRemindersToParticipants(activity, hoursBeforeStart, reminderType);
            }
        }
    }

    private void sendRemindersToParticipants(Activity activity, int hoursBeforeStart, String reminderType) {
        List<ActivityParticipation> participations = participationRepository.findByActivityId(activity.getId());
        
        for (ActivityParticipation participation : participations) {
            if (!"participated".equals(participation.getStatus())) continue;
            
            if (reminderRepository.existsByActivityIdAndUserIdAndReminderType(
                    activity.getId(), participation.getUserId(), reminderType)) {
                continue;
            }
            
            sendReminder(activity, participation.getUserId(), hoursBeforeStart, reminderType);
        }
    }

    private void sendReminder(Activity activity, Long userId, int hoursBeforeStart, String reminderType) {
        String timeDesc = hoursBeforeStart == 24 ? "24小时" : "12小时";
        String formattedTime = activity.getStartTime().format(TIME_FORMATTER);
        String location = activity.getLocation() != null ? activity.getLocation() : "线上活动";
        
        String content = String.format(
            "您报名的活动「%s」将于%s开始（距今%s），活动地点：%s。请准时参加！",
            activity.getName(),
            formattedTime,
            timeDesc,
            location
        );
        
        notificationService.sendActivityNotification(userId, activity.getId(), activity.getName(), content);
        
        ActivityReminder reminder = new ActivityReminder();
        reminder.setActivityId(activity.getId());
        reminder.setUserId(userId);
        reminder.setReminderType(reminderType);
        reminder.setSentAt(LocalDateTime.now());
        reminderRepository.save(reminder);
        
        logger.info("已发送活动提醒: 活动ID={}, 用户ID={}, 类型={}", activity.getId(), userId, reminderType);
    }
}
