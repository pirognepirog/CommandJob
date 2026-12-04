package commandJob.security;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;


/// чтение из H2
@Service
public class UserDetailsServiceImpl implements UserDetailsService {

    private final JdbcTemplate jdbc;

    public UserDetailsServiceImpl(@Qualifier("recommendationsJdbcTemplate") JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        String sql = "SELECT username, password FROM users WHERE username = ?";
        var list = jdbc.query(sql, (rs, i) -> new Object[]{
                rs.getString("username"),
                rs.getString("password")
        }, username);

        if (list.isEmpty()) {
            throw new UsernameNotFoundException("Пользователь не найден: " + username);
        }
        if (list.size() > 1) {
            throw new UsernameNotFoundException("Найдено несколько пользователей с username: " + username);
        }

        Object[] row = list.get(0);
        String uname = (String) row[0];
        String password = (String) row[1];

        // Роль: для PoC — все USER; можно добавить проверку, если username = "admin"
        String role = "admin".equals(uname) ? "ADMIN" : "USER";

        return User.withUsername(uname)
                .password(password)
                .roles(role)
                .build();
    }
}