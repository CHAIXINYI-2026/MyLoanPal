package myloanpal;

/**
 * A student who tracks money and repays a loan.
 */
public class Student extends User {
    
    public Student(String userId, String name, String password) {
        super(userId, name, password);
    }

    @Override
    public String getRole() {
        return "STUDENT";
    }
}

