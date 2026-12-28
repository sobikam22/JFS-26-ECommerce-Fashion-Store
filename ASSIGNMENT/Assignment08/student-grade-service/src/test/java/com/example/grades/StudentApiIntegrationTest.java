package com.example.grades;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** Real HTTP requests through the API, service and in-memory repository. */
class StudentApiIntegrationTest {
    private final HttpClient client = HttpClient.newHttpClient();
    private StudentApi api;

    @BeforeEach
    void start() throws IOException {
        api = new StudentApi(new StudentService(new InMemoryStudentRepository(), new GradeCalculator()), 0);
        api.start();
    }

    @AfterEach
    void stop() {
        api.close();
    }

    @Test
    void createdStudentCanBeRead() throws Exception {
        String json = "{\"id\":\"S1\",\"name\":\"Asha K\",\"mark\":75,\"grade\":\"DISTINCTION\"}";

        HttpResponse<String> created = send("POST", "/students", "id=S1&name=Asha+K&mark=75");
        HttpResponse<String> read = send("GET", "/students/S1", "");

        assertEquals(201, created.statusCode());
        assertEquals(json, created.body());
        assertEquals(200, read.statusCode());
        assertEquals(json, read.body());
        assertEquals("application/json; charset=utf-8", read.headers().firstValue("content-type").orElse(""));
    }

    @Test
    void duplicateIdReturnsConflict() throws Exception {
        send("POST", "/students", "id=S1&name=Asha&mark=60");

        assertEquals(409, send("POST", "/students", "id=S1&name=Ravi&mark=70").statusCode());
    }

    @Test
    void namesAreEscapedInJson() throws Exception {
        HttpResponse<String> response = send("POST", "/students", "id=S2&name=A%22%5C%0AB&mark=50");

        assertEquals("{\"id\":\"S2\",\"name\":\"A\\\"\\\\\\u000aB\",\"mark\":50,\"grade\":\"PASS\"}",
                response.body());
    }

    @ParameterizedTest(name = "{0} {1} [{2}] -> {3}")
    @CsvSource({
        "POST, /students, 'id=S1&name=A&mark=abc', 400",
        "POST, /students, 'id=S1&name=A&mark=101', 400",
        "POST, /students, 'id=S1&mark=50', 400",
        "POST, /students, 'id=S1&name=%zz&mark=50', 400",
        "POST, /students, '', 400",
        "GET, /students/missing, '', 404",
        "GET, /studentsX, '', 404",
        "GET, /students, '', 405",
        "DELETE, /students/S1, '', 405"
    })
    void errorResponses(String method, String path, String body, int status) throws Exception {
        assertEquals(status, send(method, path, body).statusCode());
    }

    @Test
    void highestControlCharacterIsEscaped() throws Exception {
        HttpResponse<String> response = send("POST", "/students", "id=S3&name=A%1FB&mark=50");

        assertEquals("{\"id\":\"S3\",\"name\":\"A\\u001fB\",\"mark\":50,\"grade\":\"PASS\"}", response.body());
    }

    // 4096 bytes is accepted for parsing (400: no mark); one byte more is refused (413).
    @ParameterizedTest(name = "body of {0} bytes -> {1}")
    @CsvSource({"4096, 400", "4097, 413"})
    void bodySizeLimitBoundary(int bytes, int status) throws Exception {
        String body = "name=" + "a".repeat(bytes - "name=".length());

        assertEquals(status, send("POST", "/students", body).statusCode());
    }

    private HttpResponse<String> send(String method, String path, String body) throws Exception {
        HttpRequest request = HttpRequest.newBuilder(URI.create("http://localhost:" + api.port() + path))
                .method(method, HttpRequest.BodyPublishers.ofString(body))
                .build();
        return client.send(request, HttpResponse.BodyHandlers.ofString());
    }
}
