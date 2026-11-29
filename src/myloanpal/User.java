package myloanpal;

/**
 * Abstract parent of all user roles.
 */
public abstract class User {
    private String userId;
    private String name;
    private String password;

    public User(String userId, String name, String password) {
        this.userId = userId;
        this.name = name;
        this.password = password;
    }

    public String getUserId() {
        return userId;
    }

    public String getName() {
        return name;
    }

    public String getPassword() {
        return password;
    }

    public abstract String getRole();

    public String toLine() {
        String safeId = userId.replace("|", " ");
        String safeName = name.replace("|", " ");
        String safePassword = password.replace("|", " ");
        return safeId + "|" + getRole() + "|" + safeName + "|" + safePassword;
    }

    public static User fromLine(String line) throws InvalidInputException {
        if (line == null) {
            throw new InvalidInputException("Line is null.");
        }

        String[] parts = line.split("\\|", -1);
        if (parts.length != 4) {
            throw new InvalidInputException("Invalid user record format (expected 4 fields): " + line);
        }

        String id = parts[0].trim();
        String role = parts[1].trim();
        String userName = parts[2].trim();
        String pwd = parts[3].trim();

        if (id.isEmpty() || userName.isEmpty() || pwd.isEmpty()) {
            throw new InvalidInputException("User fields cannot be empty: " + line);
        }

        if (role.equals("STUDENT")) {
            return new Student(id, userName, pwd);
        } else if (role.equals("ADMIN")) {
            return new Admin(id, userName, pwd);
        } else {
            throw new InvalidInputException("Unknown user role '" + role + "' in line: " + line);
        }
    }
}

