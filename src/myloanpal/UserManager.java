package myloanpal;

/**
 * Holds the User[] array and its counter; handles login and cloud sync.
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
        CloudSyncService.pullAllFromCloud();
        loadUsers();
        if (userId == null || password == null) {
            return null;
        }
        for (int i = 0; i < userCount; i++) {
            if (users[i].getUserId().equalsIgnoreCase(userId.trim()) && users[i].getPassword().equals(password)) {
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

    /** Creates a new student account, saves it, and returns it. The user ID is generated. */
    public User register(String name, String password, String confirm) throws InvalidInputException {
        CloudSyncService.pullAllFromCloud();
        loadUsers();
        String n = (name == null) ? "" : name.trim();
        String p = (password == null) ? "" : password;
        if (n.isEmpty()) {
            throw new InvalidInputException("Please enter your name.");
        }
        if (n.length() > 30) {
            throw new InvalidInputException("The name must be 30 characters or fewer.");
        }
        if (n.contains("|") || p.contains("|")) {
            throw new InvalidInputException("The characters | cannot be used.");
        }
        if (p.length() < 4) {
            throw new InvalidInputException("The password must be at least 4 characters.");
        }
        if (!p.equals(confirm)) {
            throw new InvalidInputException("The two passwords do not match.");
        }
        if (userCount >= users.length) {
            throw new InvalidInputException("No more accounts can be created.");
        }

        int max = 0;
        for (int i = 0; i < userCount; i++) {
            String id = users[i].getUserId();
            if (id.length() > 1 && (id.charAt(0) == 'U' || id.charAt(0) == 'u')) {
                try {
                    int number = Integer.parseInt(id.substring(1));
                    if (number > max) {
                        max = number;
                    }
                } catch (NumberFormatException e) {
                    // ignore non-U IDs
                }
            }
        }
        String newId = String.format("U%03d", max + 1);

        User user = User.fromLine(newId + "|STUDENT|" + n + "|" + p);
        users[userCount] = user;
        userCount++;
        saveUsers();
        return user;
    }
}