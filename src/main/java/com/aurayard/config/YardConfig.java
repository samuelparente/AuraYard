package com.aurayard.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration // Diz ao Spring que esta classe define configurações
@ConfigurationProperties(prefix = "yard") // Mapeia tudo o que começa com "yard."
@Getter @Setter
public class YardConfig {
    private int maxX;
    private int maxY;
    private int maxZ;
    private double moveCost;
}