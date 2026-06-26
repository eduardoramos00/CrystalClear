package pt.ipp.isep.dei.repository;

import pt.ipp.isep.dei.domain.user.User;

import java.io.Serial;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * In-memory repository of {@link User} entities (and their subtypes —
 * {@code Citizen}, {@code Journalist}, {@code PoliticalAgent},
 * {@code Administrator} and {@code EthicsCommitteeMember}).
 */
public class UserRepository implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private final List<User> users = new ArrayList<User>();

    /**
     * Persists a user.
     *
     * @param user user to save
     */
    public void save(User user) {
        if (user == null)
            throw new IllegalArgumentException("User cannot be null.");
        users.add(user);
    }

    /**
     * @return a snapshot copy of every stored user.
     */
    public List<User> findAll() {
        return new ArrayList<User>(users);
    }

    /**
     * Finds a user by email (case-insensitive).
     *
     * @param email user email
     * @return the matching user, or {@code null} if none was found
     */
    public User findByEmail(String email) {
        if (email == null || email.isBlank())
            throw new IllegalArgumentException("Email cannot be null or blank.");
        for (User user : users) {
            if (user.getEmail().equalsIgnoreCase(email))
                return user;
        }
        return null;
    }
}
