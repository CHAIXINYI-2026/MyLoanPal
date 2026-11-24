package myloanpal;

/**
 * An administrator who manages categories and views all students.
 */
public class Admin extends User {
   
    public Admin(String userId, String name, String password) {
        super(userId, name, password);
    }

    @Override
    public String getRole() {
        return "ADMIN";
    }
}

