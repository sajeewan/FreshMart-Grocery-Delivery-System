package freshmart.service;

import freshmart.model.User;
import freshmart.repository.UserRepository;
import java.sql.SQLException;


public class AuthService {

    private final UserRepository userRepository = new UserRepository();

    public User login(String email, String password) throws SQLException {
        if (email == null || email.isBlank() || password == null || password.isBlank()) {
            return null;
        }

        User user = userRepository.findByEmail(email.trim());
        if (user == null) {
            return null;
        }

        if (!password.equals(user.getPasswordHash())) {
            return null;
        }

        return user;
    }
}
