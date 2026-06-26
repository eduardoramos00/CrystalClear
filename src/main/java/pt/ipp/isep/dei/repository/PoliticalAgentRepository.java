package pt.ipp.isep.dei.repository;

import pt.ipp.isep.dei.domain.user.PoliticalAgent;
import pt.ipp.isep.dei.domain.user.User;

import java.io.Serial;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Typed view over {@link UserRepository} for the Political Agent role.
 * Provides the lookups required by US09 (search by national identification
 * number and listing of all registered political agents) without
 * duplicating the underlying user storage.
 */
public class PoliticalAgentRepository implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private final UserRepository userRepository;

    /**
     * Creates the repository bound to the underlying user storage.
     *
     * @param userRepository user repository that backs this typed view
     */
    public PoliticalAgentRepository(UserRepository userRepository) {
        if (userRepository == null) {
            throw new IllegalArgumentException("The user repository cannot be null.");
        }
        this.userRepository = userRepository;
    }

    /**
     * Returns every registered political agent.
     *
     * @return list of political agents (empty if none)
     */
    public List<PoliticalAgent> findAll() {
        List<PoliticalAgent> result = new ArrayList<>();
        for (User u : userRepository.findAll()) {
            if (u instanceof PoliticalAgent) {
                result.add((PoliticalAgent) u);
            }
        }
        return Collections.unmodifiableList(result);
    }

    /**
     * Finds a political agent by national identification number.
     *
     * @param nationalIdNumber agent national identification number
     * @return the matching agent or {@code null} if none was found
     */
    public PoliticalAgent findByNationalId(String nationalIdNumber) {
        if (nationalIdNumber == null || nationalIdNumber.isBlank()) {
            throw new IllegalArgumentException("The national identification number cannot be blank.");
        }
        for (PoliticalAgent agent : findAll()) {
            if (nationalIdNumber.equals(agent.getNationalIdNumber())) {
                return agent;
            }
        }
        return null;
    }
}
