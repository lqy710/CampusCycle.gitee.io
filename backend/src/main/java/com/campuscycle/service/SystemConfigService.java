package com.campuscycle.service;

import com.campuscycle.entity.SystemConfig;

import java.util.List;
import java.util.Map;

/**
 * 系统配置服务层接口
 */
public interface SystemConfigService {
    
    /**
     * 获取所有系统配置
     * @return 系统配置列表
     */
    List<SystemConfig> getAllConfigs();
    
    /**
     * 根据配置键获取配置值
     * @param configKey 配置键
     * @return 配置值
     */
    String getConfigValue(String configKey);
    
    /**
     * 根据配置键获取配置对象
     * @param configKey 配置键
     * @return 配置对象
     */
    SystemConfig getConfigByKey(String configKey);
    
    /**
     * 保存系统配置
     * @param config 系统配置对象
     * @return 保存后的系统配置
     */
    SystemConfig saveConfig(SystemConfig config);
    
    /**
     * 批量保存系统配置
     * @param configs 系统配置列表
     * @return 保存后的系统配置列表
     */
    List<SystemConfig> saveConfigs(List<SystemConfig> configs);
    
    /**
     * 根据ID更新系统配置
     * @param id 配置ID
     * @param config 系统配置对象
     * @return 更新后的系统配置
     */
    SystemConfig updateConfig(Long id, SystemConfig config);
    
    /**
     * 根据配置键更新配置值
     * @param configKey 配置键
     * @param configValue 配置值
     * @return 更新后的系统配置
     */
    SystemConfig updateConfigByKey(String configKey, String configValue);
    
    /**
     * 根据ID删除系统配置
     * @param id 配置ID
     */
    void deleteConfigById(Long id);
    
    /**
     * 根据配置键删除系统配置
     * @param configKey 配置键
     */
    void deleteConfigByKey(String configKey);
    
    /**
     * 获取所有启用的系统配置，以Map形式返回
     * @return 配置键值对Map
     */
    Map<String, String> getEnabledConfigsMap();
    
    /**
     * 刷新配置缓存
     */
    void refreshConfigCache();
    
    /**
     * 初始化系统默认配置
     */
    void initDefaultConfigs();
    
    /**
     * 获取系统状态信息
     * @return 系统状态信息Map
     */
    Map<String, Object> getSystemStatus();
}