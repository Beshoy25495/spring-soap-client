package com.bwagih.soap.config;

import com.bwagih.soap.SoapClient;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;

@AutoConfiguration
@EnableConfigurationProperties(SoapProperties.class)
public class SoapClientAutoConfiguration {
    @Bean
    @ConditionalOnMissingBean
    public SoapClient soapClient(SoapProperties properties) {
        return new SoapClient(properties);
    }
}
