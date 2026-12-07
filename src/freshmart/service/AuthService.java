package freshmart.service;

import freshmart.enums.UserRole;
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

    public String registerCustomer(
            String fullName,
            String nic,
            String contactNumber,
            String deliveryAddress,
            String email,
            String password,
            String confirmPassword
    ) throws SQLException {

        fullName = safe(fullName);
        nic = safe(nic);
        contactNumber = safe(contactNumber);
        deliveryAddress = safe(deliveryAddress);
        email = safe(email);
        password = password == null ? "" : password;
        confirmPassword = confirmPassword == null ? "" : confirmPassword;

        if (fullName.isEmpty()
                || nic.isEmpty()
                || contactNumber.isEmpty()
                || deliveryAddress.isEmpty()
                || email.isEmpty()
                || password.isEmpty()
                || confirmPassword.isEmpty()) {
            return "Please fill in all fields.";
        }

        if (!email.contains("@") || !email.contains(".")) {
            return "Please enter a valid email address.";
        }

        if (!password.equals(confirmPassword)) {
            return "Password and confirm password do not match.";
        }

        if (password.length() < 6) {
            return "Password must be at least 6 characters.";
        }

        if (userRepository.emailExists(email)) {
            return "This email is already registered.";
        }

        if (userRepository.nicExists(nic)) {
            return "This NIC is already registered.";
        }

        User customer = new User();
        customer.setFullName(fullName);
        customer.setNic(nic);
        customer.setContactNumber(contactNumber);
        customer.setDeliveryAddress(deliveryAddress);
        customer.setEmail(email);
        customer.setPasswordHash(password);
        customer.setRole(UserRole.CUSTOMER);

        userRepository.addCustomer(customer);
        return null;
    }

    private String safe(String value) {
        return value == null ? "" : value.trim();
    }
}
