package application;

import java.time.Duration;

import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.PageLoadStrategy;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("local")
class BrowserE2E {
    @LocalServerPort
    int port;

    @Test
    void patientRegistersSignsInChecksPlanAndSignsOut() {
        var options = new ChromeOptions();
        options.setPageLoadStrategy(PageLoadStrategy.EAGER);
        options.addArguments("--headless=new", "--window-size=1440,1000",
                "--host-resolver-rules=MAP * ~NOTFOUND, EXCLUDE localhost, EXCLUDE 127.0.0.1");
        var driver = new ChromeDriver(options);
        var wait = new WebDriverWait(driver, Duration.ofSeconds(12));
        String root = "http://127.0.0.1:" + port;
        try {
            driver.get(root + "/auth/register");
            driver.findElement(By.name("username")).sendKeys("browserPatient");
            driver.findElement(By.name("phone")).sendKeys("05000000001");
            driver.findElement(By.name("password")).sendKeys("browser-test");
            driver.findElement(By.cssSelector("#registerForm button")).click();
            wait.until(ExpectedConditions.urlToBe(root + "/auth/login"));

            driver.findElement(By.cssSelector("input[value='PATIENT']")).click();
            driver.findElement(By.id("username")).sendKeys("browserPatient");
            driver.findElement(By.id("password")).sendKeys("browser-test");
            driver.findElement(By.cssSelector("#loginForm button")).click();
            wait.until(ExpectedConditions.urlToBe(root + "/app/dashboard"));
            driver.findElement(By.cssSelector("a[href='/app/ai_assistant']")).click();
            driver.findElement(By.id("question")).sendKeys("Bugünkü öğünlerim");
            var previousReply = driver.findElement(By.cssSelector(".reply"));
            driver.findElement(By.cssSelector(".compose button")).click();
            wait.until(ExpectedConditions.stalenessOf(previousReply));
            wait.until(ExpectedConditions.textToBePresentInElementLocated(By.cssSelector(".reply"), "Öğünler"));
            assertThat(driver.findElement(By.cssSelector(".reply")).getText())
                    .contains("Öğünler", "Kayıt bulunamadı.");

            driver.findElement(By.cssSelector("form[action='/auth/logout'] button")).click();
            wait.until(ExpectedConditions.urlToBe(root + "/auth/login"));
            driver.get(root + "/app/dashboard");
            wait.until(ExpectedConditions.urlToBe(root + "/auth/login"));
        } finally {
            driver.quit();
        }
    }
}
