package com.campuscycle.controller;

import com.campuscycle.common.ResponseResult;
import com.campuscycle.entity.Campus;
import com.campuscycle.service.CampusService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 校区控制器
 */
@RestController
@RequestMapping("/api/campuses")
public class CampusController {
    
    @Autowired
    private CampusService campusService;
    
    /**
     * 获取所有校区
     */
    @GetMapping
    public ResponseResult<List<Campus>> getAllCampuses() {
        List<Campus> campuses = campusService.getAllCampuses();
        return ResponseResult.success(campuses);
    }
    
    /**
     * 根据ID获取校区
     */
    @GetMapping("/{id}")
    public ResponseResult<Campus> getCampusById(@PathVariable Long id) {
        Campus campus = campusService.getCampusById(id);
        return ResponseResult.success(campus);
    }
    
    /**
     * 创建校区
     */
    @PostMapping
    public ResponseResult<Campus> createCampus(@RequestBody Campus campus) {
        Campus createdCampus = campusService.createCampus(campus);
        return ResponseResult.success(createdCampus);
    }
    
    /**
     * 更新校区
     */
    @PutMapping("/{id}")
    public ResponseResult<Campus> updateCampus(@PathVariable Long id, @RequestBody Campus campus) {
        Campus updatedCampus = campusService.updateCampus(id, campus);
        return ResponseResult.success(updatedCampus);
    }
    
    /**
     * 删除校区
     */
    @DeleteMapping("/{id}")
    public ResponseResult<Void> deleteCampus(@PathVariable Long id) {
        campusService.deleteCampus(id);
        return ResponseResult.success();
    }
}
