import java.util.HashMap;
import java.util.Map;

public class InMemoryStudentRepository implements StudentRepository {
    private final Map<String, Student> students = new HashMap<>();
    public void save(Student s) { students.put(s.email(), s); }
    public int count() { return students.size(); }
}
