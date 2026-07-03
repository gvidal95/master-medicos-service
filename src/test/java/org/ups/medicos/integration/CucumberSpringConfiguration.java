package org.ups.medicos.integration;

import io.cucumber.spring.CucumberContextConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.ups.medicos.MedicosServiceApplication;

@CucumberContextConfiguration
@SpringBootTest(classes = MedicosServiceApplication.class)
public class CucumberSpringConfiguration {
}
