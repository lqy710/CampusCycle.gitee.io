package com.campuscycle.repository;

import com.campuscycle.entity.Notification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {

    // 根据用户ID查询通知列表，按时间倒序
    List<Notification> findByUserIdOrderByCreatedAtDesc(Long userId);

    // 根据用户ID和类型查询通知列表
    List<Notification> findByUserIdAndTypeOrderByCreatedAtDesc(Long userId, String type);

    // 根据用户ID查询未读通知数量
    long countByUserIdAndIsReadFalse(Long userId);

    // 根据用户ID和类型查询未读通知数量
    long countByUserIdAndTypeAndIsReadFalse(Long userId, String type);

    // 根据用户ID标记所有通知为已读
    @Modifying
    @Query("UPDATE Notification n SET n.isRead = true WHERE n.userId = :userId")
    void markAllAsReadByUserId(@Param("userId") Long userId);

    // 根据用户ID和类型标记所有通知为已读
    @Modifying
    @Query("UPDATE Notification n SET n.isRead = true WHERE n.userId = :userId AND n.type = :type")
    void markAllAsReadByUserIdAndType(@Param("userId") Long userId, @Param("type") String type);

    // 删除用户所有已读通知
    @Modifying
    @Query("DELETE FROM Notification n WHERE n.userId = :userId AND n.isRead = true")
    void deleteByUserIdAndIsReadTrue(@Param("userId") Long userId);
}