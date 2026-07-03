package org.ups.medicos.unit;

import io.cucumber.junit.platform.engine.Constants;
import org.junit.platform.suite.api.ConfigurationParameter;
import org.junit.platform.suite.api.IncludeEngines;
import org.junit.platform.suite.api.SelectClasspathResource;
import org.junit.platform.suite.api.Suite;

@Suite
@IncludeEngines("cucumber")
@SelectClasspathResource("features/unit")
@ConfigurationParameter(key = Constants.GLUE_PROPERTY_NAME, value = "org.ups.medicos.unit")
public class UnitCucumberSuite {
}
