package com.secmos.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

@Configuration
public class MLServiceConfig {
    
    @Value("${ml.service.url:http://localhost:5000}")
    private String mlServiceUrl;
    
    @Value("${ml.service.connection-timeout:5000}")
    private int connectionTimeout;
    
    @Value("${ml.service.read-timeout:10000}")
    private int readTimeout;
    
    @Value("${ml.service.enabled:true}")
    private boolean mlEnabled;
    
    public String getMlServiceUrl() {
        return mlServiceUrl;
    }
    
    public int getConnectionTimeout() {
        return connectionTimeout;
    }
    
    public int getReadTimeout() {
        return readTimeout;
    }
    
    public boolean isMlEnabled() {
        return mlEnabled;
    }
}