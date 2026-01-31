package com.todo_list.todo_list.security;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "jwt")
public class JwtProperties {
    private String secret = "defaultSecretKeyThatIsVeryLongForDevelopmentOnly123!"; // قيمة افتراضية
    private long expiration = 86400000; // 24 hours
}
