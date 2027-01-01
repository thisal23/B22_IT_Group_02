package group02.m06.support;

import group02.common.Config;
import group02.m06.pages.AdminLoginPage;
import group02.m06.pages.AdminSalesPage;
import group02.m06.pages.BuyPlantPage;
import group02.m06.pages.CatalogPage;
import group02.m06.pages.ClientLoginPage;
import group02.m06.pages.MyPurchasesPage;
import group02.m06.pages.PlantDetailsPage;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

/**
 * The browser for one UI scenario and its page objects. Started and closed by UiHooks.
 * Chrome runs headless at 1280x800 by default; -Dheadless=false shows the window.
 */
public class Browser {

    private final M06Context ctx;

    public Browser(M06Context ctx) {
        this.ctx = ctx;
    }

    public void start() {
        ChromeOptions options = new ChromeOptions();
        if (Config.headless()) {
            options.addArguments("--headless=new");
        }
        options.addArguments("--window-size=1280,800", "--no-sandbox", "--disable-dev-shm-usage",
                "--disable-background-networking", "--disable-component-update");
        ctx.driver = new ChromeDriver(options);
    }

    public void quit() {
        if (ctx.driver != null) {
            ctx.driver.quit();
            ctx.driver = null;
        }
    }

    public WebDriver driver() {
        return ctx.driver;
    }

    public CatalogPage catalog() {
        return new CatalogPage(ctx.driver);
    }

    public PlantDetailsPage details() {
        return new PlantDetailsPage(ctx.driver);
    }

    public BuyPlantPage buy() {
        return new BuyPlantPage(ctx.driver);
    }

    public ClientLoginPage clientLogin() {
        return new ClientLoginPage(ctx.driver);
    }

    public MyPurchasesPage myPurchases() {
        return new MyPurchasesPage(ctx.driver);
    }

    public AdminLoginPage adminLogin() {
        return new AdminLoginPage(ctx.driver);
    }

    public AdminSalesPage adminSales() {
        return new AdminSalesPage(ctx.driver);
    }
}
