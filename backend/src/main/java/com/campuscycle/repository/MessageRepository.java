package com.campuscycle.repository;

import com.campuscycle.entity.Message;
import com.campuscycle.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

/**
 * 消息Repository
 */
public interface MessageRepository extends JpaRepository<Message, Long> {
    
    /**
     * 获取两个用户之间的消息列表
     * @param user1 用户1
     * @param user2 用户2
     * @param user3 用户1（用于或条件）
     * @param user4 用户2（用于或条件）
     * @return 消息列表
     */
    List<Message> findBySenderAndReceiverOrSenderAndReceiverOrderByCreatedAtAsc(User user1, User user2, User user3, User user4);
    
    /**
     * 根据接收者获取未读消息数量
     * @param receiver 接收者
     * @param isRead 是否已读
     * @return 未读消息数量
     */
    long countByReceiverAndIsRead(User receiver, Integer isRead);
    
    /**
     * 将消息标记为已读
     * @param receiver 接收者
     * @param sender 发送者
     * @param isRead 是否已读（0-未读，1-已读）
     * @return 更新的数量
     */
    @Modifying
    @Query("update Message m set m.isRead = 1 where m.receiver = :receiver and m.sender = :sender and m.isRead = :isRead")
    int updateByReceiverAndSenderAndIsRead(@Param("receiver") User receiver, @Param("sender") User sender, @Param("isRead") Integer isRead);
    
    /**
     * 获取用户的对话列表（每个对话包含最后一条消息）
     * @param userId 当前用户ID
     * @return 对话列表
     */
    @Query(value = "SELECT m.* FROM t_message m WHERE m.created_at = (SELECT MAX(m2.created_at) FROM t_message m2 WHERE (m2.sender_id = :userId OR m2.receiver_id = :userId) AND ((m2.sender_id = m.sender_id AND m2.receiver_id = m.receiver_id) OR (m2.sender_id = m.receiver_id AND m2.receiver_id = m.sender_id))) ORDER BY m.created_at DESC", nativeQuery = true)
    List<Message> findLastMessagesForConversations(@Param("userId") Long userId);
    
    /**
     * 获取用户与另一个用户之间的未读消息数量
     * @param receiver 接收者
     * @param sender 发送者
     * @return 未读消息数量
     */
    long countByReceiverAndSenderAndIsRead(User receiver, User sender, Integer isRead);
    
    /**
     * 撤回消息
     * @param messageId 消息ID
     * @param sender 发送者
     * @return 更新的数量
     */
    @Modifying
    @Query("update Message m set m.status = 1, m.content = '你撤回了一条消息' where m.id = :messageId and m.sender.id = :senderId and m.status = 0")
    int recallMessage(@Param("messageId") Long messageId, @Param("senderId") Long senderId);
    
    /**
     * 删除单条消息
     */
    @Modifying
    @Query("delete from Message m where m.id = :messageId")
    void deleteMessage(@Param("messageId") Long messageId);
    
    /**
     * 获取所有消息总数
     */
    long count();
    
    /**
     * 分页获取所有消息（按时间倒序）
     */
    @Query("SELECT m FROM Message m ORDER BY m.createdAt DESC")
    List<Message> findAllOrderByCreatedAtDesc();
    
    /**
     * 根据内容搜索消息
     */
    @Query("SELECT m FROM Message m WHERE m.content LIKE %:keyword% ORDER BY m.createdAt DESC")
    List<Message> searchByContent(@Param("keyword") String keyword);
}
