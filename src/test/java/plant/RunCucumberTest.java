package plant;

import org.junit.platform.suite.api.ConfigurationParameter;
import org.junit.platform.suite.api.IncludeEngines;
import org.junit.platform.suite.api.SelectClasspathResource;
import org.junit.platform.suite.api.Suite;

import static io.cucumber.junit.platform.engine.Constants.GLUE_PROPERTY_NAME;

@Suite
@IncludeEngines("cucumber")
@SelectClasspathResource("features/plant_api.feature")
@SelectClasspathResource("features/plant_ui.feature")
@ConfigurationParameter(key = GLUE_PROPERTY_NAME, value = "plant")
public class RunCucumberTest {
}
