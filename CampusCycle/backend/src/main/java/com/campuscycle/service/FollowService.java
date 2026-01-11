package com.campuscycle.service;

import com.campuscycle.common.BusinessException;

/**
 * 关注服务接口
 */
public interface FollowService {
    
    /**
     * 关注用户
     * @param followedId 被关注用户ID
     * @param currentUserId 当前用户ID
     * @throws BusinessException 业务异常
     */
    void followUser(Long followedId, Long currentUserId) throws BusinessException;
    
    /**
     * 取消关注用户
     * @param followedId 被关注用户ID
     * @param currentUserId 当前用户ID
     * @throws BusinessException 业务异常
     */
    void unfollowUser(Long followedId, Long currentUserId) throws BusinessException;
    
    /**
     * 检查是否已关注用户
     * @param followedId 被关注用户ID
     * @param currentUserId 当前用户ID
     * @return 是否已关注
     * @throws BusinessException 业务异常
     */
    boolean isFollowing(Long followedId, Long currentUserId) throws BusinessException;
    
    /**
     * 获取用户的粉丝数量
     * @param userId 用户ID
     * @return 粉丝数量
     * @throws BusinessException 业务异常
     */
    long getFanCount(Long userId) throws BusinessException;
    
    /**
     * 获取用户的关注数量
     * @param userId 用户ID
     * @return 关注数量
     * @throws BusinessException 业务异常
     */
    long getFollowCount(Long userId) throws BusinessException;
}