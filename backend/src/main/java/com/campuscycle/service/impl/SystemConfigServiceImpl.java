package com.campuscycle.service.impl;

import com.campuscycle.entity.SystemConfig;
import com.campuscycle.repository.SystemConfigRepository;
import com.campuscycle.service.SystemConfigService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;


/**
 * 系统配置服务层实现类
 */
@Service
public class SystemConfigServiceImpl implements SystemConfigService {

    @Autowired
    private SystemConfigRepository systemConfigRepository;

    /**
     * 获取所有系统配置
     * @return 系统配置列表
     */
    @Override
    public List<SystemConfig> getAllConfigs() {
        return systemConfigRepository.findAll();
    }

    /**
     * 根据配置键获取配置值
     * @param configKey 配置键
     * @return 配置值
     */
    @Override
    @Cacheable(value = "systemConfig", key = "#configKey")
    public String getConfigValue(String configKey) {
        Optional<SystemConfig> configOptional = systemConfigRepository.findByConfigKey(configKey);
        return configOptional.map(SystemConfig::getConfigValue).orElse(null);
    }

    /**
     * 根据配置键获取配置对象
     * @param configKey 配置键
     * @return 配置对象
     */
    @Override
    public SystemConfig getConfigByKey(String configKey) {
        return systemConfigRepository.findByConfigKey(configKey).orElse(null);
    }

    /**
     * 保存系统配置
     * @param config 系统配置对象
     * @return 保存后的系统配置
     */
    @Override
    @CacheEvict(value = "systemConfig", key = "#config.configKey", allEntries = false)
    public SystemConfig saveConfig(SystemConfig config) {
        // 查找是否已存在该配置
        Optional<SystemConfig> existingConfig = systemConfigRepository.findByConfigKey(config.getConfigKey());
        if (existingConfig.isPresent()) {
            // 如果存在，更新现有配置
            SystemConfig oldConfig = existingConfig.get();
            oldConfig.setConfigValue(config.getConfigValue());
            oldConfig.setConfigName(config.getConfigName());
            oldConfig.setConfigType(config.getConfigType());
            if (config.getStatus() != null) {
                oldConfig.setStatus(config.getStatus());
            }
            // 保留原有sort值
            return systemConfigRepository.save(oldConfig);
        } else {
            // 如果不存在，创建新配置并设置默认值
            if (config.getSort() == null) {
                config.setSort(999); // 设置默认排序值
            }
            if (config.getStatus() == null) {
                config.setStatus(1); // 默认启用
            }
            return systemConfigRepository.save(config);
        }
    }

    /**
     * 批量保存系统配置
     * @param configs 系统配置列表
     * @return 保存后的系统配置列表
     */
    @Override
    @CacheEvict(value = "systemConfig", allEntries = true)
    public List<SystemConfig> saveConfigs(List<SystemConfig> configs) {
        // 处理每个配置项，设置默认值
        List<SystemConfig> processedConfigs = new ArrayList<>();
        for (SystemConfig config : configs) {
            // 查找是否已存在该配置
            Optional<SystemConfig> existingConfig = systemConfigRepository.findByConfigKey(config.getConfigKey());
            if (existingConfig.isPresent()) {
                // 如果存在，更新现有配置
                SystemConfig oldConfig = existingConfig.get();
                oldConfig.setConfigValue(config.getConfigValue());
                oldConfig.setConfigName(config.getConfigName());
                oldConfig.setConfigType(config.getConfigType());
                oldConfig.setStatus(config.getStatus());
                // 保留原有sort值
                processedConfigs.add(oldConfig);
            } else {
                // 如果不存在，创建新配置并设置默认值
                if (config.getSort() == null) {
                    config.setSort(999); // 设置默认排序值
                }
                processedConfigs.add(config);
            }
        }
        return systemConfigRepository.saveAll(processedConfigs);
    }

    /**
     * 根据ID更新系统配置
     * @param id 配置ID
     * @param config 系统配置对象
     * @return 更新后的系统配置
     */
    @Override
    @CacheEvict(value = "systemConfig", allEntries = true)
    public SystemConfig updateConfig(Long id, SystemConfig config) {
        Optional<SystemConfig> existingConfig = systemConfigRepository.findById(id);
        if (existingConfig.isPresent()) {
            SystemConfig updateConfig = existingConfig.get();
            updateConfig.setConfigKey(config.getConfigKey());
            updateConfig.setConfigValue(config.getConfigValue());
            updateConfig.setConfigName(config.getConfigName());
            updateConfig.setConfigType(config.getConfigType());
            updateConfig.setDescription(config.getDescription());
            updateConfig.setStatus(config.getStatus());
            updateConfig.setSort(config.getSort());
            return systemConfigRepository.save(updateConfig);
        }
        return null;
    }

    /**
     * 根据配置键更新配置值
     * @param configKey 配置键
     * @param configValue 配置值
     * @return 更新后的系统配置
     */
    @Override
    @CacheEvict(value = "systemConfig", key = "#configKey", allEntries = false)
    public SystemConfig updateConfigByKey(String configKey, String configValue) {
        Optional<SystemConfig> existingConfig = systemConfigRepository.findByConfigKey(configKey);
        if (existingConfig.isPresent()) {
            SystemConfig updateConfig = existingConfig.get();
            updateConfig.setConfigValue(configValue);
            return systemConfigRepository.save(updateConfig);
        }
        return null;
    }

    /**
     * 根据ID删除系统配置
     * @param id 配置ID
     */
    @Override
    @CacheEvict(value = "systemConfig", allEntries = true)
    public void deleteConfigById(Long id) {
        systemConfigRepository.deleteById(id);
    }

    /**
     * 根据配置键删除系统配置
     * @param configKey 配置键
     */
    @Override
    @CacheEvict(value = "systemConfig", key = "#configKey", allEntries = false)
    public void deleteConfigByKey(String configKey) {
        systemConfigRepository.deleteByConfigKey(configKey);
    }

    /**
     * 获取所有启用的系统配置，以Map形式返回
     * @return 配置键值对Map
     */
    @Override
    @Cacheable(value = "enabledSystemConfigs")
    public Map<String, String> getEnabledConfigsMap() {
        Iterable<SystemConfig> configs = systemConfigRepository.findByStatusOrderBySortAsc(1);
        Map<String, String> configMap = new HashMap<>();
        for (SystemConfig config : configs) {
            configMap.put(config.getConfigKey(), config.getConfigValue());
        }
        return configMap;
    }

    /**
     * 刷新配置缓存
     */
    @Override
    @CacheEvict(value = {"systemConfig", "enabledSystemConfigs"}, allEntries = true)
    public void refreshConfigCache() {
        // 清空缓存
    }

    /**
     * 初始化系统默认配置
     */
    @Override
    @CacheEvict(value = {"systemConfig", "enabledSystemConfigs"}, allEntries = true)
    public void initDefaultConfigs() {
        // 性能优化配置
        saveDefaultConfig("system.max.threads", "200", "最大线程数", "number", "系统允许的最大线程数", 1, 1);
        saveDefaultConfig("system.cache.expire.time", "3600", "缓存过期时间(秒)", "number", "系统缓存的过期时间，单位为秒", 1, 2);
        saveDefaultConfig("system.upload.max.size", "5242880", "最大上传大小(字节)", "number", "单个文件的最大上传大小，单位为字节", 1, 3);
        saveDefaultConfig("system.page.size", "10", "默认分页大小", "number", "系统默认的分页大小", 1, 4);
        
        // 平台参数配置
        saveDefaultConfig("platform.name", "CampusCycle校园闲置交易平台", "平台名称", "string", "平台的名称", 1, 5);
        saveDefaultConfig("platform.logo", "/images/logo.png", "平台Logo", "string", "平台的Logo图片路径", 1, 6);
        saveDefaultConfig("platform.description", "校园闲置交易平台，方便师生之间的物品交易", "平台描述", "string", "平台的描述信息", 1, 7);
        saveDefaultConfig("platform.contact.email", "admin@campuscycle.com", "联系邮箱", "string", "平台的联系邮箱", 1, 8);
        saveDefaultConfig("platform.contact.phone", "13800138000", "联系电话", "string", "平台的联系电话", 1, 9);
        
        // 权限管理配置
        saveDefaultConfig("permission.user.can.create.product", "true", "用户是否可以发布商品", "boolean", "控制普通用户是否可以发布商品", 1, 10);
        saveDefaultConfig("permission.user.can.delete.product", "true", "用户是否可以删除商品", "boolean", "控制普通用户是否可以删除自己发布的商品", 1, 11);
        saveDefaultConfig("permission.user.can.edit.product", "true", "用户是否可以编辑商品", "boolean", "控制普通用户是否可以编辑自己发布的商品", 1, 12);
        saveDefaultConfig("permission.product.auto.approve", "false", "商品是否自动审核", "boolean", "控制商品是否自动通过审核，true为自动审核", 1, 13);
        
        saveDefaultConfig("tryon.render_quality", "medium", "虚拟试穿渲染质量", "string", "虚拟试穿的渲染质量：low, medium, high", 1, 14);
        saveDefaultConfig("tryon.load_timeout", "30", "虚拟试穿加载超时时间", "number", "试穿模型加载的超时时间（秒）", 1, 15);
        saveDefaultConfig("tryon.save_history", "true", "是否保存试穿历史", "boolean", "是否保存用户试穿历史记录", 1, 16);
        saveDefaultConfig("tryon.daily_limit", "50", "每日试穿次数限制", "number", "用户每日试穿次数限制", 1, 17);
    }
    
    /**
     * 应用启动时间
     */
    private static final long START_TIME = System.currentTimeMillis();
    
    /**
     * 获取系统状态信息
     * @return 系统状态信息Map
     */
    @Override
    public Map<String, Object> getSystemStatus() {
        Map<String, Object> statusMap = new HashMap<>();
        
        // 系统基本状态
        statusMap.put("status", "运行中");
        statusMap.put("version", "1.0.0");
        statusMap.put("updateAvailable", false);
        
        // 计算运行时间
        long uptime = System.currentTimeMillis() - START_TIME;
        long days = uptime / (24 * 60 * 60 * 1000);
        long hours = (uptime % (24 * 60 * 60 * 1000)) / (60 * 60 * 1000);
        long minutes = (uptime % (60 * 60 * 1000)) / (60 * 1000);
        long seconds = (uptime % (60 * 1000)) / 1000;
        
        String uptimeString = days + "天 " + hours + "小时 " + minutes + "分 " + seconds + "秒";
        statusMap.put("uptime", uptimeString);
        
        // 获取存储使用情况
        try {
            File root = new File(".");
            long totalSpace = root.getTotalSpace();
            long freeSpace = root.getFreeSpace();
            long usedSpace = totalSpace - freeSpace;
            double usagePercent = (double) usedSpace / totalSpace * 100;
            
            statusMap.put("storageUsage", Math.round(usagePercent));
            statusMap.put("storageTotal", Math.round((double) totalSpace / (1024 * 1024 * 1024))); // 转换为GB
        } catch (Exception e) {
            // 如果获取存储信息失败，使用默认值
            statusMap.put("storageUsage", 45);
            statusMap.put("storageTotal", 100);
        }
        
        return statusMap;
    }

    /**
     * 保存默认配置
     * @param configKey 配置键
     * @param configValue 配置值
     * @param configName 配置名称
     * @param configType 配置类型
     * @param description 配置描述
     * @param status 状态
     * @param sort 排序
     */
    private void saveDefaultConfig(String configKey, String configValue, String configName, 
                                  String configType, String description, Integer status, Integer sort) {
        Optional<SystemConfig> existingConfig = systemConfigRepository.findByConfigKey(configKey);
        if (!existingConfig.isPresent()) {
            SystemConfig config = new SystemConfig();
            config.setConfigKey(configKey);
            config.setConfigValue(configValue);
            config.setConfigName(configName);
            config.setConfigType(configType);
            config.setDescription(description);
            config.setStatus(status);
            config.setSort(sort);
            systemConfigRepository.save(config);
        }
    }
}