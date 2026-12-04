package com.aiinterview.config;

import com.aiinterview.content.service.TeachingContentService;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

@Configuration(proxyBeanMethods = false)
@Profile("local-speech")
class LocalSpeechLaunchConfiguration {
    @Bean
    ApplicationRunner localSpeechTeachingContent(TeachingContentService teachingContent) {
        return args -> teachingContent.install();
    }
}
