package com.domino.video.job;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(VideoGenerationProperties.class)
public class VideoGenerationConfig {
}

