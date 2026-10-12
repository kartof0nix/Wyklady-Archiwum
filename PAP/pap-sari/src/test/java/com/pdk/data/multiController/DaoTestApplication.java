package com.pdk.data.multiController;

import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication(scanBasePackages = {
        "com.pdk.data.CZ",
        "com.pdk.data.Base",
        "com.pdk.data.multiController"
})
@EntityScan(basePackages = {
        "com.pdk.data.PKP",
        "com.pdk.data.CZ",
        "com.pdk.data.Base"
})
@EnableJpaRepositories(basePackages = {
        "com.pdk.data.PKP",
        "com.pdk.data.CZ",
        "com.pdk.data.Base"
})
public class DaoTestApplication {
}
