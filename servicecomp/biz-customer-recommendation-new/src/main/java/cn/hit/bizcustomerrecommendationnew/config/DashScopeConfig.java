package cn.hit.bizcustomerrecommendationnew.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "dashscope")
public class DashScopeConfig {
    private String apiKey = "sk-f828a0a60e9845478c27a41db51d64d4" ;

    public String getApiKey() {
        return apiKey;
    }

    public void setApiKey(String apiKey) {
        this.apiKey = apiKey;
    }
}
