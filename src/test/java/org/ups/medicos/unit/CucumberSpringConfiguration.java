package org.ups.medicos.unit;

import io.cucumber.spring.CucumberContextConfiguration;
import org.springframework.test.context.ContextConfiguration;

/**
 * Las pruebas unitarias no usan Spring (dependencias dobladas con Mockito), pero
 * cucumber-spring exige una clase de configuración de contexto alcanzable en el
 * classpath de pruebas una vez que el motor cucumber-spring está presente.
 */
@CucumberContextConfiguration
@ContextConfiguration(classes = CucumberSpringConfiguration.class)
public class CucumberSpringConfiguration {
}
