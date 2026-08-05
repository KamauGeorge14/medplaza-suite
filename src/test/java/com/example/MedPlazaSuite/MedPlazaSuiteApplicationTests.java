package com.example.MedPlazaSuite;

import com.medplaza.suite.MedPlazaSuiteApplication;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * Spring Boot application context test.
 *
 * @Disabled because this test requires a full MySQL database connection.
 * Unit tests are in com.medplaza.suite.service.ConsultationServiceTest
 * Web layer tests are in com.medplaza.suite.controller.AuthControllerTest
 */
@Disabled("Requires MySQL — run ConsultationServiceTest and AuthControllerTest instead")
@SpringBootTest(classes = MedPlazaSuiteApplication.class)
public class MedPlazaSuiteApplicationTests {

    @Test
    void contextLoads() {
        // Disabled — requires live MySQL connection
    }
}
