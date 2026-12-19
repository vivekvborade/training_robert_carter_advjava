public class UserService {
    private final UserRepository repo;

    public UserService(UserRepository repo) {
        this.repo = repo;
    }

    public String getUserName(int id) {
        return repo.findById(id).map(user -> user.name)
                .orElseThrow(() -> new IllegalArgumentException("No user " + id));
    }

    public void rename(int id, String newName) {
        User u = repo.findById(id).orElseThrow();
        u.name = newName;
        repo.save(u);
    }
}