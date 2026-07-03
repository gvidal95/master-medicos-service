package org.ups.medicos.functional;

import io.cucumber.junit.platform.engine.Constants;
import org.junit.platform.suite.api.ConfigurationParameter;
import org.junit.platform.suite.api.IncludeEngines;
import org.junit.platform.suite.api.SelectClasspathResource;
import org.junit.platform.suite.api.Suite;

@Suite
@IncludeEngines("cucumber")
@SelectClasspathResource("features/functional")
@ConfigurationParameter(key = Constants.GLUE_PROPERTY_NAME, value = "org.ups.medicos.functional")
public class FunctionalCucumberSuite {
}
