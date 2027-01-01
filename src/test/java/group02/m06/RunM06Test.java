package group02.m06;

import org.junit.platform.suite.api.ConfigurationParameter;
import org.junit.platform.suite.api.IncludeEngines;
import org.junit.platform.suite.api.SelectClasspathResource;
import org.junit.platform.suite.api.Suite;

import static io.cucumber.junit.platform.engine.Constants.GLUE_PROPERTY_NAME;
import static io.cucumber.junit.platform.engine.Constants.PLUGIN_PROPERTY_NAME;

/**
 * Runs the Member 06 features (Plant Catalog, Plant Details, Buy Plant).
 * mvn test -Dtest=RunM06Test
 * Only the scenarios without a known bug: add -Dcucumber.filter.tags="@m06 and not @known"
 */
@Suite
@IncludeEngines("cucumber")
@SelectClasspathResource("features/m06")
@ConfigurationParameter(key = GLUE_PROPERTY_NAME, value = "group02.m06")
@ConfigurationParameter(key = PLUGIN_PROPERTY_NAME,
        value = "pretty, summary, html:target/m06/cucumber-report.html, json:target/m06/cucumber-report.json, io.qameta.allure.cucumber7jvm.AllureCucumber7Jvm")
public class RunM06Test {
}
