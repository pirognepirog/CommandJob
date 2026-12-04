package commandJob.security;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/auth")
public class ChangePasswordController {

    private final JdbcTemplate jdbc;
    private final PasswordEncoder encoder;

    public ChangePasswordController(@Qualifier("recommendationsJdbcTemplate") JdbcTemplate jdbc,
                                    PasswordEncoder encoder) {
        this.jdbc = jdbc;
        this.encoder = encoder;
    }

    @PostMapping("/change-password")
    public ResponseEntity<?> changePassword(@RequestBody Map<String, String> body,
                                            Authentication auth) {
        String oldPassword = body.get("oldPassword");
        String newPassword = body.get("newPassword");

        if (oldPassword == null || newPassword == null) {
            return ResponseEntity.badRequest().body(Map.of("error", "Укажите oldPassword и newPassword"));
        }

        String username = auth.getName();
        String currentHash = jdbc.queryForObject(
                "SELECT password FROM users WHERE username = ?",
                String.class, username);

        if (currentHash == null || !encoder.matches(oldPassword, currentHash)) {
            return ResponseEntity.status(403).body(Map.of("error", "Неверный текущий пароль"));
        }

        String newHash = encoder.encode(newPassword);
        jdbc.update("UPDATE users SET password = ? WHERE username = ?", newHash, username);

        return ResponseEntity.ok(Map.of("message", "Пароль изменён"));
    }
}