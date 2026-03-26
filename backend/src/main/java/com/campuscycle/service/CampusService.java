package com.campuscycle.service;

import com.campuscycle.entity.Campus;

import java.util.List;

/**
 * 校区服务接口
 */
public interface CampusService {
    
    /**
     * 获取所有校区
     * @return 校区列表
     */
    List<Campus> getAllCampuses();
    
    /**
     * 根据ID获取校区
     * @param id 校区ID
     * @return 校区信息
     */
    Campus getCampusById(Long id);
    
    /**
     * 创建校区
     * @param campus 校区信息
     * @return 创建的校区信息
     */
    Campus createCampus(Campus campus);
    
    /**
     * 更新校区
     * @param id 校区ID
     * @param campus 校区信息
     * @return 更新后的校区信息
     */
    Campus updateCampus(Long id, Campus campus);
    
    /**
     * 删除校区
     * @param id 校区ID
     */
    void deleteCampus(Long id);
}
