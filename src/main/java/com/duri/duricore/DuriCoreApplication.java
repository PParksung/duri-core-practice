package com.duri.duricore;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication
@ComponentScan(
    basePackages = "com.duri.duricore",
    excludeFilters = @ComponentScan.Filter(
        type = FilterType.REGEX,
        pattern = "com\\.duri\\.duricore\\.chat\\..*"
    )
)
@EntityScan(basePackages = {
    "com.duri.duricore.entity",
    "com.duri.duricore.community.entity"
})
@EnableJpaRepositories(basePackages = {
    "com.duri.duricore.repository",
    "com.duri.duricore.community.repository"
})
public class DuriCoreApplication {

    public static void main(String[] args) {
        SpringApplication.run(DuriCoreApplication.class, args);
    }
}
