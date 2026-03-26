package com.campuscycle.controller;

import com.campuscycle.common.ResponseResult;
import com.campuscycle.entity.SystemConfig;
import com.campuscycle.service.SystemConfigService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 系统配置控制器
 */
@RestController
@RequestMapping("/api/system/config")
@PreAuthorize("hasRole('ADMIN')") // 只有管理员可以访问这些接口
public class SystemConfigController {

    @Autowired
    private SystemConfigService systemConfigService;

    /**
     * 获取所有系统配置
     * @return 系统配置列表
     */
    @GetMapping("/all")
    public ResponseEntity<ResponseResult<List<SystemConfig>>> getAllConfigs() {
        List<SystemConfig> configs = systemConfigService.getAllConfigs();
        return ResponseEntity.ok(ResponseResult.success(configs));
    }

    /**
     * 获取所有启用的系统配置，以Map形式返回
     * @return 配置键值对Map
     */
    @GetMapping("/enabled")
    public ResponseEntity<ResponseResult<Map<String, String>>> getEnabledConfigs() {
        Map<String, String> configs = systemConfigService.getEnabledConfigsMap();
        return ResponseEntity.ok(ResponseResult.success(configs));
    }

    /**
     * 根据配置键获取配置值
     * @param configKey 配置键
     * @return 配置值
     */
    @GetMapping("/value/{configKey}")
    public ResponseEntity<ResponseResult<String>> getConfigValue(@PathVariable String configKey) {
        String value = systemConfigService.getConfigValue(configKey);
        return ResponseEntity.ok(ResponseResult.success(value));
    }

    /**
     * 根据配置键获取配置对象
     * @param configKey 配置键
     * @return 配置对象
     */
    @GetMapping("/{configKey}")
    public ResponseEntity<ResponseResult<SystemConfig>> getConfigByKey(@PathVariable String configKey) {
        SystemConfig config = systemConfigService.getConfigByKey(configKey);
        return ResponseEntity.ok(ResponseResult.success(config));
    }

    /**
     * 保存系统配置
     * @param config 系统配置对象
     * @return 保存后的系统配置
     */
    @PostMapping("/save")
    public ResponseEntity<ResponseResult<SystemConfig>> saveConfig(@RequestBody SystemConfig config) {
        SystemConfig savedConfig = systemConfigService.saveConfig(config);
        return ResponseEntity.ok(ResponseResult.success(savedConfig));
    }

    /**
     * 批量保存系统配置
     * @param configs 系统配置列表
     * @return 保存后的系统配置列表
     */
    @PostMapping("/batch-save")
    public ResponseEntity<ResponseResult<List<SystemConfig>>> batchSaveConfigs(@RequestBody List<SystemConfig> configs) {
        try {
            List<SystemConfig> savedConfigs = systemConfigService.saveConfigs(configs);
            return ResponseEntity.ok(ResponseResult.success(savedConfigs));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.ok(ResponseResult.error(500, "保存配置失败: " + e.getMessage()));
        }
    }

    /**
     * 根据ID更新系统配置
     * @param id 配置ID
     * @param config 系统配置对象
     * @return 更新后的系统配置
     */
    @PutMapping("/update/{id}")
    public ResponseEntity<ResponseResult<SystemConfig>> updateConfig(@PathVariable Long id, @RequestBody SystemConfig config) {
        SystemConfig updatedConfig = systemConfigService.updateConfig(id, config);
        return ResponseEntity.ok(ResponseResult.success(updatedConfig));
    }

    /**
     * 根据配置键更新配置值
     * @param configKey 配置键
     * @param configValue 配置值
     * @return 更新后的系统配置
     */
    @PutMapping("/update-by-key/{configKey}")
    public ResponseEntity<ResponseResult<SystemConfig>> updateConfigByKey(@PathVariable String configKey, @RequestBody Map<String, String> request) {
        String configValue = request.get("configValue");
        SystemConfig updatedConfig = systemConfigService.updateConfigByKey(configKey, configValue);
        return ResponseEntity.ok(ResponseResult.success(updatedConfig));
    }

    /**
     * 根据ID删除系统配置
     * @param id 配置ID
     * @return 删除结果
     */
    @DeleteMapping("/delete/{id}")
    public ResponseEntity<ResponseResult<String>> deleteConfig(@PathVariable Long id) {
        systemConfigService.deleteConfigById(id);
        return ResponseEntity.ok(ResponseResult.success("配置删除成功"));
    }

    /**
     * 根据配置键删除系统配置
     * @param configKey 配置键
     * @return 删除结果
     */
    @DeleteMapping("/delete-by-key/{configKey}")
    public ResponseEntity<ResponseResult<String>> deleteConfigByKey(@PathVariable String configKey) {
        systemConfigService.deleteConfigByKey(configKey);
        return ResponseEntity.ok(ResponseResult.success("配置删除成功"));
    }

    /**
     * 刷新配置缓存
     * @return 刷新结果
     */
    @PostMapping("/refresh-cache")
    public ResponseEntity<ResponseResult<String>> refreshConfigCache() {
        systemConfigService.refreshConfigCache();
        return ResponseEntity.ok(ResponseResult.success("缓存刷新成功"));
    }

    /**
     * 初始化系统默认配置
     * @return 初始化结果
     */
    @PostMapping("/init-defaults")
    public ResponseEntity<ResponseResult<String>> initDefaultConfigs() {
        systemConfigService.initDefaultConfigs();
        return ResponseEntity.ok(ResponseResult.success("默认配置初始化成功"));
    }
    
    /**
     * 获取系统状态信息
     * @return 系统状态信息
     */
    @GetMapping("/status")
    public ResponseEntity<ResponseResult<Map<String, Object>>> getSystemStatus() {
        Map<String, Object> status = systemConfigService.getSystemStatus();
        return ResponseEntity.ok(ResponseResult.success(status));
    }
}