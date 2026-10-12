package com.pdk.data.Base;

import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication(scanBasePackages = {
        "com.pdk.data.Base"
})
@EnableJpaRepositories(basePackages = {
        "com.pdk.data.Base"
})
public class GetPkpIdTestApplication {
}
