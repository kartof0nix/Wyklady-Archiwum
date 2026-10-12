package com.pdk.data.Base;

import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication(scanBasePackages = {
        "com.pdk.data"
})
@EnableJpaRepositories(basePackages = {
        "com.pdk.data"
})
public class StationMappingTestApplication {
}
