package com.example.grades;

import java.io.IOException;

public final class App {
    private App() {
    }

    public static void main(String[] args) throws IOException {
        StudentService service = new StudentService(new InMemoryStudentRepository(), new GradeCalculator());
        StudentApi api = new StudentApi(service, 8080);
        api.start();
        System.out.println("Listening on http://localhost:" + api.port() + "/students");
    }
}
