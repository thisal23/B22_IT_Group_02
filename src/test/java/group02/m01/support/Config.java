package group02.m01.support;

public class Config {
    public static final String BASE_URL = System.getProperty("baseUrl", "http://localhost:8080");
    public static final String ADMIN_URL = BASE_URL + "/admin";
    public static final String CLIENT_URL = BASE_URL + "/client";
    public static final String API_URL = BASE_URL + "/api";
}
