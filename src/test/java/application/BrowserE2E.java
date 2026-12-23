package application;

import java.time.Duration;
import java.io.ByteArrayInputStream;
import io.qameta.allure.Allure;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.junit.jupiter.api.extension.TestExecutionExceptionHandler;
import org.openqa.selenium.OutputType;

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

    private ChromeDriver driver;
    private WebDriverWait wait;
    private String root;

    @RegisterExtension
    final TestExecutionExceptionHandler screenshot = (context, failure) -> {
        try {
            Allure.addAttachment("Hata anı", "image/png",
                    new ByteArrayInputStream(driver.getScreenshotAs(OutputType.BYTES)), ".png");
        } catch (RuntimeException screenshotFailure) {
            failure.addSuppressed(screenshotFailure);
        }
        throw failure;
    };

    @BeforeEach
    void openBrowser() {
        var options = new ChromeOptions();
        options.setPageLoadStrategy(PageLoadStrategy.EAGER);
        options.addArguments("--headless=new", "--window-size=1440,1000",
                "--host-resolver-rules=MAP * ~NOTFOUND, EXCLUDE localhost, EXCLUDE 127.0.0.1");
        driver = new ChromeDriver(options);
        wait = new WebDriverWait(driver, Duration.ofSeconds(12));
        root = "http://127.0.0.1:" + port;
    }

    @AfterEach
    void closeBrowser() {
        if (driver != null) driver.quit();
    }

    private void register(String username, String phone) {
        driver.get(root + "/auth/register");
        driver.findElement(By.name("username")).sendKeys(username);
        driver.findElement(By.name("phone")).sendKeys(phone);
        driver.findElement(By.name("password")).sendKeys("browser-test");
        driver.findElement(By.cssSelector("#registerForm button")).click();
    }

    private void createPatient(String username, String phone) {
        register(username, phone);
        wait.until(ExpectedConditions.urlToBe(root + "/auth/login"));
    }

    private void login(String username, String password) {
        driver.findElement(By.cssSelector("input[value='PATIENT']")).click();
        driver.findElement(By.id("username")).sendKeys(username);
        driver.findElement(By.id("password")).sendKeys(password);
        driver.findElement(By.cssSelector("#loginForm button")).click();
    }

    @Test
    void anonymousVisitorIsRedirectedToLogin() {
        driver.get(root + "/app/dashboard");
        wait.until(ExpectedConditions.urlToBe(root + "/auth/login"));
        assertThat(driver.findElement(By.id("loginForm")).isDisplayed()).isTrue();
    }

    @Test
    void wrongPasswordDoesNotCreateSession() {
        createPatient("wrongPasswordPatient", "05000000003");
        login("wrongPasswordPatient", "invalid-password");
        wait.until(ExpectedConditions.textToBePresentInElementLocated(By.cssSelector(".alert"), "Giriş başarısız"));
        driver.get(root + "/app/dashboard");
        wait.until(ExpectedConditions.urlToBe(root + "/auth/login"));
    }

    @Test
    void duplicateUsernameWithDifferentPhoneIsRejected() {
        createPatient("duplicatePatient", "05000000004");
        register("duplicatePatient", "05000000005");
        wait.until(ExpectedConditions.textToBePresentInElementLocated(By.cssSelector(".alert"), "zaten kayıtlı"));
        assertThat(driver.getCurrentUrl()).isEqualTo(root + "/auth/register");
    }

    @Test
    void patientRegistersSignsInChecksPlanAndSignsOut() {
        createPatient("browserPatient", "05000000001");
        login("browserPatient", "browser-test");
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
    }

    @Test
    void patientOpeningDoctorPanelReturnsToPatientDashboard() {
        createPatient("panelPatient", "05000000006");
        login("panelPatient", "browser-test");
        wait.until(ExpectedConditions.urlToBe(root + "/app/dashboard"));

        driver.get(root + "/panel/doctor_dashboard");

        wait.until(ExpectedConditions.urlToBe(root + "/app/dashboard"));
        assertThat(driver.findElement(By.cssSelector("a[href='/app/ai_assistant']")).isDisplayed()).isTrue();
    }
}
