package application;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.WebSocket;
import java.time.Duration;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.CompletableFuture;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("local")
@DisplayName("Web uygulaması entegrasyon testleri")
class ApplicationTest {
    @LocalServerPort
    int port;

    private final HttpClient client = HttpClient.newBuilder().cookieHandler(new java.net.CookieManager()).build();

    private HttpResponse<String> get(String path) throws Exception {
        return client.send(HttpRequest.newBuilder(URI.create("http://localhost:" + port + path))
                .timeout(Duration.ofSeconds(15)).build(), HttpResponse.BodyHandlers.ofString());
    }

    @DisplayName("Giriş ve kayıt formları kullanıcı adı alanıyla görüntülenir")
    @Test
    void rendersThymeleafForms() throws Exception {
        assertThat(get("/auth/login").body()).contains("loginForm", "name=\"username\"");
        assertThat(get("/auth/register").body()).contains("registerForm", "name=\"username\"");
    }

    @DisplayName("Oturum açmayan ziyaretçi giriş sayfasına yönlendirilir")
    @Test
    void redirectsAnonymousVisitors() throws Exception {
        for (String path : new String[]{"/", "/app/dashboard", "/panel/doctor_dashboard"}) {
            var response = get(path);
            assertThat(response.statusCode()).isEqualTo(302);
            assertThat(response.headers().firstValue("Location").orElseThrow()).endsWith("/auth/login");
        }
    }

    @DisplayName("Oyun odası WebSocket üzerinden yanıt verir")
    @Test
    void opensGameRoom() throws Exception {
        var reply = new CompletableFuture<String>();
        var listener = new WebSocket.Listener() {
            @Override
            public CompletableFuture<?> onText(WebSocket socket, CharSequence data, boolean last) {
                reply.complete(data.toString());
                return null;
            }
        };
        var socket = client.newWebSocketBuilder()
                .buildAsync(URI.create("ws://localhost:" + port + "/oyunSocket/test"), listener)
                .get(10, TimeUnit.SECONDS);
        socket.sendText("{\"tip\":\"GIRIS\",\"nick\":\"test\"}", true).join();
        assertThat(reply.get(10, TimeUnit.SECONDS)).contains("OYUNCU_LISTESI", "test");
        socket.sendClose(WebSocket.NORMAL_CLOSURE, "done").join();
    }

    private HttpResponse<String> post(String path, String data) throws Exception {
        return client.send(HttpRequest.newBuilder(URI.create("http://localhost:" + port + path))
                .header("Content-Type", "application/x-www-form-urlencoded")
                .POST(HttpRequest.BodyPublishers.ofString(data)).build(), HttpResponse.BodyHandlers.ofString());
    }

    @DisplayName("Uzman onayından sonra hasta kendi öğünlerini, ilaçlarını ve mesajlarını görür")
    @Test
    void rendersRolePages(@org.springframework.beans.factory.annotation.Autowired org.springframework.jdbc.core.JdbcTemplate db) throws Exception {
        var ids = new java.util.HashMap<String, Long>();
        for (String role : new String[]{"DOCTOR", "DIETITIAN", "PATIENT"}) {
            String credentials = "username=" + role + "&password=test";
            String connections = role.equals("PATIENT")
                    ? "&selectedDoctorId=" + ids.get("DOCTOR") + "&selectedDietitianId=" + ids.get("DIETITIAN") : "";
            assertThat(post("/auth/register", credentials + "&role=" + role + "&phone=" + role + connections)
                    .statusCode()).isEqualTo(302);
            ids.put(role, db.queryForObject("select id from users where username = ?", Long.class, role));
            assertThat(post("/auth/login", credentials + "&selectedRole=" + role).statusCode()).isEqualTo(302);
            String pages = switch (role) {
                case "DOCTOR" -> "doctor_dashboard medication_schedule patient_meal_plan approval_list expert_message";
                case "DIETITIAN" -> "dietitian_dashboard diyetisyen_dashboard meal_schedule patient_medication_plan approval_list expert_message";
                default -> "dashboard ai_assistant patient_meals patient_medications game_room send_message messages";
            };
            for (String page : pages.split(" ")) {
                String path = (role.equals("PATIENT") ? "/app/" : "/panel/") + page;
                var response = get(path);
                assertThat(response.statusCode()).as(path).isEqualTo(200);
                assertThat(response.body()).as(path).contains("/auth/logout").doesNotContain("th:replace");
            }
            assertThat(post("/auth/logout", "").statusCode()).isEqualTo(302);
        }

        long patient = ids.get("PATIENT");
        for (String role : new String[]{"DOCTOR", "DIETITIAN"}) {
            assertThat(post("/auth/login", "username=" + role + "&password=test&selectedRole=" + role)
                    .statusCode()).isEqualTo(302);
            String path = role.equals("DOCTOR") ? "/panel/medication_schedule" : "/panel/meal_schedule";
            String selected = path + "?patientId=" + patient;
            assertThat(get(selected).statusCode()).isEqualTo(403);
            assertThat(get("/panel/approval_list").body()).contains("PATIENT");
            assertThat(post("/panel/approval_list", "approve=" + patient).statusCode()).isEqualTo(302);
            assertThat(get(selected).body()).contains("PATIENT");
            String sample = role.equals("DOCTOR") ? "SamplePill" : "SampleMeal";
            String fields = role.equals("DOCTOR") ? "medicationName=SamplePill&dosage=Test&period=Test" : "mealName=SampleMeal&portion=Test";
            assertThat(post(path, "patientId=" + patient + "&day=Pazartesi&" + fields).statusCode()).isEqualTo(302);
            assertThat(get(selected).body()).contains(sample);
            assertThat(post("/panel/expert_message", "recipientId=" + patient + "&messageContent=Hello")
                    .statusCode()).isEqualTo(302);
            post("/auth/logout", "");
        }
        post("/auth/login", "username=PATIENT&password=test&selectedRole=PATIENT");
        assertThat(get("/app/send_message").body()).contains("Hello");
        assertThat(get("/app/patient_meals").body()).contains("SampleMeal").doesNotContain("SamplePill");
        assertThat(get("/app/patient_medications").body()).contains("SamplePill").doesNotContain("SampleMeal");
        assertThat(post("/app/ai_assistant", "question=plan").statusCode()).isEqualTo(200);
    }

    @DisplayName("Kullanıcı adı, TC numarası veya telefon tek başına eşleşirse kayıt reddedilir")
    @Test
    void registrationChecksEachUniqueFieldIndependently() throws Exception {
        String base = "&role=PATIENT&password=test";
        assertThat(post("/auth/register", "username=firstPerson&tcNo=10000000011&phone=05000000111" + base)
                .statusCode()).isEqualTo(302);
        for (String fields : new String[]{
                "username=firstPerson&tcNo=10000000022&phone=05000000222",
                "username=secondPerson&tcNo=10000000011&phone=05000000222",
                "username=secondPerson&tcNo=10000000022&phone=05000000111"}) {
            var response = post("/auth/register", fields + base);
            assertThat(response.statusCode()).isEqualTo(200);
            assertThat(response.body()).contains("zaten kayıtlı");
        }
        assertThat(post("/auth/register", "username=secondPerson&tcNo=10000000022&phone=05000000222" + base)
                .statusCode()).isEqualTo(302);
    }

    @DisplayName("Çıkış yapan kullanıcı aynı istemciyle hasta paneline erişemez")
    @Test
    void logoutRevokesDashboardAccessForSameClient() throws Exception {
        String credentials = "username=logoutPatient&password=test";
        assertThat(post("/auth/register", credentials + "&role=PATIENT&phone=05000000007").statusCode())
                .isEqualTo(302);
        assertThat(post("/auth/login", credentials + "&selectedRole=PATIENT").statusCode()).isEqualTo(302);
        assertThat(get("/app/dashboard").statusCode()).isEqualTo(200);

        assertThat(post("/auth/logout", "").statusCode()).isEqualTo(302);
        var response = get("/app/dashboard");
        assertThat(response.statusCode()).isEqualTo(302);
        assertThat(response.headers().firstValue("Location").orElseThrow()).endsWith("/auth/login");
    }
}
