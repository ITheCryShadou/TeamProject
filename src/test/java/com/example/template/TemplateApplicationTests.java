package com.example.template;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = {
    "jwt.secret=1234567890123456789012345678901234567890123456789012345678901234",
    "app.seed.demo-users=false"
})
class TemplateApplicationTests {

    @Test
    void contextLoads() {
    }
}
