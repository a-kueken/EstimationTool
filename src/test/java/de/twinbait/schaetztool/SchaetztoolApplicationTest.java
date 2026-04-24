package de.twinbait.schaetztool;

import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
@Epic("Schaetztool")
@Feature("Application Context")
class SchaetztoolApplicationTest {

    @Test
    void contextLoads() {
        // Verifies that the Spring application context starts successfully
    }
}
