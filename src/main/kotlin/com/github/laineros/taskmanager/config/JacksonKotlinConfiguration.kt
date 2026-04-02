package com.github.laineros.taskmanager.config

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import tools.jackson.databind.JacksonModule
import tools.jackson.module.kotlin.kotlinModule

@Configuration
class JacksonKotlinConfiguration {

    /**
     * Spring Boot 4 подмешивает все бины [JacksonModule] в JsonMapper, в том числе для WebFlux HTTP message codecs.
     */
    @Bean
    fun kotlinJacksonModule(): JacksonModule = kotlinModule()
}
