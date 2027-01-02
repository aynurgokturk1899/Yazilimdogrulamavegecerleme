package application;

import java.time.Duration;
import java.io.ByteArrayInputStream;
import io.qameta.allure.Allure;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.junit.jupiter.api.extension.TestExecutionExceptionHandler;
import org.openqa.selenium.OutputType;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.PageLoadStrategy;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.openqa.selenium.support.ui.Select;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("local")
@DisplayName("Tarayıcıda uçtan uca kullanıcı işlemleri")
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
        submitRegistration(username, phone);
    }

    private void submitRegistration(String username, String phone) {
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
        login(username, password, "PATIENT");
    }

    private void login(String username, String password, String role) {
        driver.findElement(By.cssSelector("input[value='" + role + "']")).click();
        driver.findElement(By.id("username")).sendKeys(username);
        driver.findElement(By.id("password")).sendKeys(password);
        driver.findElement(By.cssSelector("#loginForm button")).click();
    }

    @DisplayName("Hasta, doktor onayından sonra doktorun eklediği ilacı görür")
    @Test
    void patientReadsMedicationAfterDoctorApproval() {
        approveAndPublishPlan("DOCTOR", "selectedDoctorId", "doctor", "05000000011", "05000000012");
    }

    @DisplayName("Hasta, diyetisyen onayından sonra diyetisyenin eklediği öğünü görür")
    @Test
    void patientReadsMealAfterDietitianApproval() {
        approveAndPublishPlan("DIETITIAN", "selectedDietitianId", "dietitian", "05000000013", "05000000014");
    }

    private void approveAndPublishPlan(String role, String field, String panel, String expertPhone, String patientPhone) {
        String expert = "expert" + panel;
        String patient = "patientOf" + panel;
        driver.get(root + "/auth/register");
        new Select(driver.findElement(By.name("role"))).selectByValue(role);
        submitRegistration(expert, expertPhone);
        wait.until(ExpectedConditions.urlToBe(root + "/auth/login"));

        driver.get(root + "/auth/register");
        new Select(driver.findElement(By.name(field))).selectByVisibleText(expert);
        submitRegistration(patient, patientPhone);
        wait.until(ExpectedConditions.urlToBe(root + "/auth/login"));
        login(expert, "browser-test", role);
        String dashboard = root + "/panel/" + panel + "_dashboard";
        wait.until(ExpectedConditions.urlToBe(dashboard));
        driver.get(root + "/panel/approval_list");
        var approve = By.xpath("//tr[contains(.,'" + patient + "')]//button[@name='approve']");
        var button = wait.until(ExpectedConditions.elementToBeClickable(approve));
        button.click();
        wait.until(ExpectedConditions.stalenessOf(button));
        assertThat(driver.findElements(approve)).isEmpty();
        driver.get(dashboard);
        wait.until(ExpectedConditions.textToBePresentInElementLocated(By.tagName("body"), patient));

        boolean doctor = role.equals("DOCTOR");
        String marker = doctor ? "BrowserPill" : "BrowserPortion";
        driver.get(root + (doctor ? "/panel/medication_schedule" : "/panel/meal_schedule"));
        driver.findElement(By.partialLinkText(patient)).click();
        var form = driver.findElement(By.id(doctor ? "addMedicationForm" : "anaForm"));
        form.findElement(By.name(doctor ? "medicationName" : "portion")).sendKeys(marker);
        if (doctor) form.findElement(By.name("dosage")).sendKeys("Test");
        form.findElement(By.cssSelector("button[type='submit']")).click();
        wait.until(ExpectedConditions.stalenessOf(form));
        driver.findElement(By.cssSelector("form[action='/auth/logout'] button")).click();
        wait.until(ExpectedConditions.urlToBe(root + "/auth/login"));
        login(patient, "browser-test");
        wait.until(ExpectedConditions.urlToBe(root + "/app/dashboard"));
        driver.get(root + (doctor ? "/app/patient_medications" : "/app/patient_meals"));
        String item = doctor ? ".ilac-adi span" : ".oday-portion span";
        assertThat(driver.findElements(By.cssSelector(item)))
                .extracting(element -> element.getDomProperty("textContent")).contains(marker);
    }

    @DisplayName("Oturumsuz ziyaretçi hasta paneli yerine giriş formunu görür")
    @Test
    void anonymousVisitorIsRedirectedToLogin() {
        driver.get(root + "/app/dashboard");
        wait.until(ExpectedConditions.urlToBe(root + "/auth/login"));
        assertThat(driver.findElement(By.id("loginForm")).isDisplayed()).isTrue();
    }

    @DisplayName("Yanlış şifreyle giriş denemesi hasta paneline erişim sağlamaz")
    @Test
    void wrongPasswordDoesNotCreateSession() {
        createPatient("wrongPasswordPatient", "05000000003");
        login("wrongPasswordPatient", "invalid-password");
        wait.until(ExpectedConditions.textToBePresentInElementLocated(By.cssSelector(".alert"), "Giriş başarısız"));
        driver.get(root + "/app/dashboard");
        wait.until(ExpectedConditions.urlToBe(root + "/auth/login"));
    }

    @DisplayName("Telefon farklı olsa bile kayıtlı kullanıcı adıyla yeni hesap açılamaz")
    @Test
    void duplicateUsernameWithDifferentPhoneIsRejected() {
        createPatient("duplicatePatient", "05000000004");
        register("duplicatePatient", "05000000005");
        wait.until(ExpectedConditions.textToBePresentInElementLocated(By.cssSelector(".alert"), "zaten kayıtlı"));
        assertThat(driver.getCurrentUrl()).isEqualTo(root + "/auth/register");
    }

    @DisplayName("Hasta kayıt olur, giriş yapar, planını sorgular ve çıkış yapar")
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

    @DisplayName("Doktor panelini açmaya çalışan hasta kendi paneline döner")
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
