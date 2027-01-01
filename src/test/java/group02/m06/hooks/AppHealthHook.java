package group02.m06.hooks;

import group02.common.Config;
import io.cucumber.java.BeforeAll;
import io.restassured.RestAssured;

/**
 * Stops the run with one clear message when the app is not up, instead of 63 confusing failures.
 * SRS v2.2 gives the health endpoint GET /api/health.
 */
public class AppHealthHook {

    @BeforeAll
    public static void appIsRunning() {
        int status;
        try {
            status = RestAssured.get(Config.baseUrl() + "/api/health").statusCode();
        } catch (Exception e) {
            throw new IllegalStateException("The QA Training App is not running at " + Config.baseUrl()
                    + ". Start it first (Deployment Guide), or set -Dbase.url=...", e);
        }
        if (status != 200) {
            throw new IllegalStateException("GET /api/health returned " + status + " at " + Config.baseUrl());
        }
    }
}
