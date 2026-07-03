package org.ups.medicos.functional;

import io.cucumber.spring.CucumberContextConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.ups.medicos.MedicosServiceApplication;

@CucumberContextConfiguration
@SpringBootTest(classes = MedicosServiceApplication.class, webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class CucumberSpringConfiguration {
}
