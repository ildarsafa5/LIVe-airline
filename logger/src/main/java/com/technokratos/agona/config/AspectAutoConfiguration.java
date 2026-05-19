package com.technokratos.agona.config;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.LoggerContext;
import ch.qos.logback.classic.encoder.PatternLayoutEncoder;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.ConsoleAppender;
import ch.qos.logback.core.FileAppender;
import com.technokratos.agona.aspect.MyLogger;
import com.technokratos.agona.config.property.LoggerProperties;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.EnableAspectJAutoProxy;

import java.io.File;


@AutoConfiguration
@EnableAspectJAutoProxy(proxyTargetClass = true)
@ComponentScan("com.technokratos.agona")
public class AspectAutoConfiguration {

    private final LoggerProperties loggerProperties;

    public AspectAutoConfiguration(LoggerProperties loggerProperties) {
        this.loggerProperties = loggerProperties;
    }


    @Bean
    public MyLogger myLogger() {
        return new MyLogger(logger());
    }

    @Bean
    public Logger logger() {
        LoggerContext context = (LoggerContext) LoggerFactory.getILoggerFactory();
        Logger logger = context.getLogger("com.technokratos.agona");
        logger.setAdditive(false);

        if ("debug".equals(loggerProperties.getLevel())) {
            logger.setLevel(Level.DEBUG);
        }

        PatternLayoutEncoder encoder = new PatternLayoutEncoder();
        encoder.setContext(context);
        encoder.setPattern("%d{yyyy-MM-dd HH:mm:ss.SSS} %-5level --- %X{module} %X{realClass} : %msg%n");
        encoder.start();

        if ("true".equals(loggerProperties.getOutput())) {
            if (logger.getAppender("MY-FILE") == null) {
                FileAppender<ILoggingEvent> fileAppender = new FileAppender<>();
                fileAppender.setContext(context);
                fileAppender.setName("MY-FILE");
                fileAppender.setFile(loggerProperties.getFilePath());

                fileAppender.setEncoder(encoder);
                new File(loggerProperties.getFilePath()).getParentFile().mkdirs();
                fileAppender.start();
                logger.addAppender(fileAppender);
            }
        } else {
            if (logger.getAppender("MY-CONSOLE") == null) {
                ConsoleAppender<ILoggingEvent> consoleAppender = new ConsoleAppender<>();
                consoleAppender.setContext(context);
                consoleAppender.setName("MY-CONSOLE");

                consoleAppender.setEncoder(encoder);
                consoleAppender.start();
                logger.addAppender(consoleAppender);
            }
        }

        return logger;
    }
}
