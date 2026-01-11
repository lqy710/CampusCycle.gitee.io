package com.campuscycle.service.impl;

import com.campuscycle.common.BusinessException;
import com.campuscycle.entity.Follow;
import com.campuscycle.entity.User;
import com.campuscycle.repository.FollowRepository;
import com.campuscycle.repository.UserRepository;
import com.campuscycle.service.FollowService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;

/**
 * 关注服务实现类
 */
@Service
public class FollowServiceImpl implements FollowService {
    
    @Autowired
    private FollowRepository followRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    /**
     * 关注用户
     */
    @Override
    @Transactional
    public void followUser(Long followedId, Long currentUserId) throws BusinessException {
        // 获取关注者和被关注者
        User follower = userRepository.findById(currentUserId)
                .orElseThrow(() -> new BusinessException("关注者不存在"));
        
        User followed = userRepository.findById(followedId)
                .orElseThrow(() -> new BusinessException("被关注者不存在"));
        
        // 检查是否已经关注
        if (followRepository.existsByFollowerAndFollowed(follower, followed)) {
            throw new BusinessException("已经关注过该用户");
        }
        
        // 创建关注关系
        Follow follow = new Follow();
        follow.setFollower(follower);
        follow.setFollowed(followed);
        follow.setCreatedAt(new Date());
        follow.setUpdatedAt(new Date());
        
        followRepository.save(follow);
    }
    
    /**
     * 取消关注用户
     */
    @Override
    @Transactional
    public void unfollowUser(Long followedId, Long currentUserId) throws BusinessException {
        // 获取关注者和被关注者
        User follower = userRepository.findById(currentUserId)
                .orElseThrow(() -> new BusinessException("关注者不存在"));
        
        User followed = userRepository.findById(followedId)
                .orElseThrow(() -> new BusinessException("被关注者不存在"));
        
        // 检查是否已经关注
        if (!followRepository.existsByFollowerAndFollowed(follower, followed)) {
            throw new BusinessException("未关注该用户");
        }
        
        // 删除关注关系
        followRepository.deleteByFollowerAndFollowed(follower, followed);
    }
    
    /**
     * 检查是否已关注用户
     */
    @Override
    public boolean isFollowing(Long followedId, Long currentUserId) throws BusinessException {
        // 获取关注者和被关注者
        User follower = userRepository.findById(currentUserId)
                .orElseThrow(() -> new BusinessException("关注者不存在"));
        
        User followed = userRepository.findById(followedId)
                .orElseThrow(() -> new BusinessException("被关注者不存在"));
        
        return followRepository.existsByFollowerAndFollowed(follower, followed);
    }
    
    /**
     * 获取用户的粉丝数量
     */
    @Override
    public long getFanCount(Long userId) throws BusinessException {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException("用户不存在"));
        
        return followRepository.countByFollowed(user);
    }
    
    /**
     * 获取用户的关注数量
     */
    @Override
    public long getFollowCount(Long userId) throws BusinessException {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException("用户不存在"));
        
        return followRepository.countByFollower(user);
    }
}