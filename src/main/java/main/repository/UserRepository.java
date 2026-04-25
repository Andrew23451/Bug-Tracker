package main.repository;

import main.model.user.User;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Repository class for managing User entities.
 * Provides methods for user storage, retrieval, and existence checks.
 * This class is designed as a concrete implementation and should not be extended.
 */
public final class UserRepository {
    private final Map<String, User> users = new HashMap<>();

    /**
     * Constructs a new UserRepository with initial user data.
     *
     * @param usersList the initial list of users to populate the repository
     */
    public UserRepository(final List<User> usersList) {
        for (User u : usersList) {
            users.put(u.getUsername(), u);
        }
    }

    /**
     * Checks if a user exists in the repository.
     *
     * @param username the username to check
     * @return true if the user exists, false otherwise
     */
    public boolean exists(final String username) {
        return users.containsKey(username);
    }

    /**
     * Retrieves a user by username.
     *
     * @param username the username of the user to retrieve
     * @return the User object, or null if not found
     */
    public User get(final String username) {
        return users.get(username);
    }

    /**
     * Updates an existing user in the repository.
     *
     * @param user the user to update
     */
    public void update(final User user) {
        users.put(user.getUsername(), user);
    }

    /**
     * Saves a user to the repository (adds or updates).
     *
     * @param user the user to save
     */
    public void save(final User user) {
        users.put(user.getUsername(), user);
    }

    /**
     * Retrieves all users from the repository.
     *
     * @return a list of all users
     */
    public List<User> getAll() {
        return List.copyOf(users.values());
    }
}
