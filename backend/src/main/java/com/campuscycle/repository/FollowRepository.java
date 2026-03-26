package com.campuscycle.repository;

import com.campuscycle.entity.Follow;
import com.campuscycle.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * 关注关系Repository
 */
public interface FollowRepository extends JpaRepository<Follow, Long> {
    
    /**
     * 检查用户是否已关注另一个用户
     * @param follower 关注者
     * @param followed 被关注者
     * @return 关注关系是否存在
     */
    boolean existsByFollowerAndFollowed(User follower, User followed);
    
    /**
     * 获取用户的关注数量
     * @param follower 关注者
     * @return 关注数量
     */
    long countByFollower(User follower);
    
    /**
     * 获取用户的粉丝数量
     * @param followed 被关注者
     * @return 粉丝数量
     */
    long countByFollowed(User followed);
    
    /**
     * 删除关注关系
     * @param follower 关注者
     * @param followed 被关注者
     */
    void deleteByFollowerAndFollowed(User follower, User followed);
    
    /**
     * 获取用户作为关注者或被关注者的所有关注关系
     * @param follower 关注者
     * @param followed 被关注者
     * @return 关注关系列表
     */
    java.util.List<Follow> findByFollowerOrFollowed(User follower, User followed);
}