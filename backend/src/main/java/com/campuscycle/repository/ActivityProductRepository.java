package com.campuscycle.repository;

import com.campuscycle.entity.ActivityProduct;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ActivityProductRepository extends JpaRepository<ActivityProduct, Long> {
    
    // 根据活动ID查询商品
    List<ActivityProduct> findByActivityId(Long activityId);
    
    // 根据活动ID和商品ID查询
    ActivityProduct findByActivityIdAndProductId(Long activityId, Long productId);
    
    // 删除活动的所有商品关联
    void deleteByActivityId(Long activityId);
}