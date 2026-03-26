package com.campuscycle.service;



public interface ConfigNotificationService {
    void notifyConfigChanged(String configKey, String configValue);
}
