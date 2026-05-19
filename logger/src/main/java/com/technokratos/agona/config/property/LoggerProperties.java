package com.technokratos.agona.config.property;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

@Configuration
public class LoggerProperties {
    private final String output;
    private final String filePath;
    private final String level;

    public LoggerProperties(@Value("${logger.file:false}") String output,
                            @Value("${logger.filePath:./logs/mylogs.log}") String filePath,
                            @Value("${logger.level:info}") String level) {
        this.output = output;
        this.filePath = filePath;
        this.level = level;
    }

    public String getOutput() {
        return output;
    }

    public String getFilePath() {
        return filePath;
    }

    public String getLevel() {
        return level;
    }
}
