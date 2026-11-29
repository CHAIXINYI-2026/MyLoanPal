package myloanpal;

/**
 * Holds the User[] array and its counter; handles login.
 */
public class UserManager {
 
    private static final String FILE_PATH = "data/users.txt";
    private User[] users;
    private int userCount;

    public UserManager() {
        this.users = new User[100];
        this.userCount = 0;
        loadUsers();
    }

    public void loadUsers() {
        userCount = 0;
        String[] lines = FileManager.readLines(FILE_PATH);
        for (int i = 0; i < lines.length; i++) {
            try {
                User u = User.fromLine(lines[i]);
                if (userCount < users.length) {
                    users[userCount] = u;
                    userCount++;
                } else {
                    System.out.println("Warning: User array is full, skipping remaining users.");
                    break;
                }
            } catch (InvalidInputException e) {
                System.out.println("Warning: " + e.getMessage());
            }
        }
    }

    public void saveUsers() {
        String[] lines = new String[userCount];
        for (int i = 0; i < userCount; i++) {
            lines[i] = users[i].toLine();
        }
        FileManager.writeLines(FILE_PATH, lines, userCount);
    }

    public User login(String userId, String password) {
        if (userId == null || password == null) {
            return null;
        }
        for (int i = 0; i < userCount; i++) {
            if (users[i].getUserId().equals(userId) && users[i].getPassword().equals(password)) {
                return users[i];
            }
        }
        return null;
    }

    public User[] getUsers() {
        return users;
    }

    public int getUserCount() {
        return userCount;
    }
}

