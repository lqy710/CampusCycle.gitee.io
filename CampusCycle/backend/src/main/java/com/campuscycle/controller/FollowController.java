package com.campuscycle.controller;

import com.campuscycle.common.ResponseResult;
import com.campuscycle.entity.User;
import com.campuscycle.service.FollowService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

/**
 * 关注控制器
 */
@RestController
@RequestMapping("/api/follows")
public class FollowController {
    
    @Autowired
    private FollowService followService;
    
    /**
     * 关注用户
     * @param followedId 被关注用户ID
     * @param principal 当前用户
     * @return 响应结果
     */
    @PostMapping("/follow/{followedId}")
    public ResponseResult<?> followUser(@PathVariable Long followedId, @AuthenticationPrincipal Object principal) {
        // 确保principal是User类型
        if (!(principal instanceof User)) {
            return ResponseResult.error(401, "未认证或认证信息无效");
        }
        User currentUser = (User) principal;
        followService.followUser(followedId, currentUser.getId());
        return ResponseResult.success("关注成功");
    }
    
    /**
     * 取消关注用户
     * @param followedId 被关注用户ID
     * @param principal 当前用户
     * @return 响应结果
     */
    @PostMapping("/unfollow/{followedId}")
    public ResponseResult<?> unfollowUser(@PathVariable Long followedId, @AuthenticationPrincipal Object principal) {
        // 确保principal是User类型
        if (!(principal instanceof User)) {
            return ResponseResult.error(401, "未认证或认证信息无效");
        }
        User currentUser = (User) principal;
        followService.unfollowUser(followedId, currentUser.getId());
        return ResponseResult.success("取消关注成功");
    }
    
    /**
     * 检查是否已关注用户
     * @param followedId 被关注用户ID
     * @param principal 当前用户
     * @return 响应结果
     */
    @GetMapping("/check/{followedId}")
    public ResponseResult<Boolean> checkFollow(@PathVariable Long followedId, @AuthenticationPrincipal Object principal) {
        // 确保principal是User类型
        if (!(principal instanceof User)) {
            return ResponseResult.success(false);
        }
        User currentUser = (User) principal;
        boolean isFollowing = followService.isFollowing(followedId, currentUser.getId());
        return ResponseResult.success(isFollowing);
    }
    
    /**
     * 获取用户的粉丝数量
     * @param userId 用户ID
     * @return 响应结果
     */
    @GetMapping("/fans/count/{userId}")
    public ResponseResult<Long> getFanCount(@PathVariable Long userId) {
        long fanCount = followService.getFanCount(userId);
        return ResponseResult.success(fanCount);
    }
    
    /**
     * 获取用户的关注数量
     * @param userId 用户ID
     * @return 响应结果
     */
    @GetMapping("/following/count/{userId}")
    public ResponseResult<Long> getFollowCount(@PathVariable Long userId) {
        long followCount = followService.getFollowCount(userId);
        return ResponseResult.success(followCount);
    }
}