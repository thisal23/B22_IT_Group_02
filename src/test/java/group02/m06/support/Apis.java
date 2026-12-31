package group02.m06.support;

import group02.common.Config;
import group02.m06.api.AdminApi;
import group02.m06.api.AuthApi;
import group02.m06.api.CatalogApi;
import group02.m06.api.PurchaseApi;

/** The API clients for one scenario. PicoContainer gives every step class the same instance. */
public class Apis {

    public final AuthApi auth = new AuthApi();
    public final CatalogApi catalog = new CatalogApi();
    public final PurchaseApi purchases = new PurchaseApi();
    private final M06Context ctx;
    private AdminApi admin;
    private StoreSetup setup;

    public Apis(M06Context ctx) {
        this.ctx = ctx;
    }

    public AdminApi admin() {
        if (admin == null) {
            ctx.adminToken = auth.adminToken(Config.adminUsername(), Config.adminPassword());
            admin = new AdminApi(ctx.adminToken);
        }
        return admin;
    }

    public StoreSetup setup() {
        if (setup == null) {
            setup = new StoreSetup(admin(), ctx.data);
        }
        return setup;
    }

    public String clientToken() {
        if (ctx.clientToken == null) {
            ctx.clientToken = auth.clientToken(Config.clientUsername(), Config.clientPassword());
        }
        return ctx.clientToken;
    }
}
