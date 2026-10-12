package com.pdk.data.PKP;

import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication(scanBasePackages = {
        "com.pdk.data.PKP",
        "com.pdk.data.api"
})
@EnableJpaRepositories(basePackages = {
        "com.pdk.data.PKP",
        "com.pdk.data.api"
})
public class PkpTestApplication {
}