package commandJob.user;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class UserService {

    private final JdbcTemplate jdbc;

    public UserService(@Qualifier("recommendationsJdbcTemplate") JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public Optional<UUID> findUniqueIdByUsername(String username) {
        List<UUID> ids = jdbc.query(
                "SELECT id FROM users WHERE username = ?",
                (rs, i) -> rs.getObject("id", UUID.class),
                username);
        return ids.size() == 1 ? Optional.of(ids.get(0)) : Optional.empty();
    }

    public String getFullName(UUID userId) {
        return jdbc.queryForObject(
                "SELECT first_name || ' ' || last_name FROM users WHERE id = ?",
                String.class,
                userId);
    }

    public Optional<String> findUsernameById(UUID userId) {
        List<String> names = jdbc.query(
                "SELECT username FROM users WHERE id = ?",
                (rs, i) -> rs.getString("username"),
                userId);
        return names.isEmpty() ? Optional.empty() : Optional.of(names.get(0));
    }

}