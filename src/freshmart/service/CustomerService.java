package freshmart.service;

import freshmart.enums.UserRole;
import freshmart.model.User;
import freshmart.repository.UserRepository;
import java.sql.SQLException;
import java.util.List;


public class CustomerService {

    private final UserRepository userRepository = new UserRepository();

    public List<User> getCustomers() {
        return searchCustomers(null);
    }

    public List<User> searchCustomers(String searchText) {
        try {
            return userRepository.searchCustomers(searchText);
        } catch (SQLException ex) {
            throw new IllegalStateException(
                    "Could not load customers. Check that MySQL is running.",
                    ex
            );
        }
    }

    public void addCustomer(
            String fullName,
            String nic,
            String contactNumber,
            String deliveryAddress,
            String email,
            String password
    ) {
        User customer = buildCustomer(
                0,
                fullName,
                nic,
                contactNumber,
                deliveryAddress,
                email,
                password,
                true,
                null
        );

        try {
            if (userRepository.emailExists(customer.getEmail())) {
                throw new IllegalArgumentException("This email is already registered.");
            }
            if (userRepository.nicExists(customer.getNic())) {
                throw new IllegalArgumentException("This NIC is already registered.");
            }
            userRepository.addCustomer(customer);
        } catch (SQLException ex) {
            throw new IllegalStateException("Could not add customer: " + ex.getMessage(), ex);
        }
    }

    public void updateCustomer(
            User existing,
            String fullName,
            String nic,
            String contactNumber,
            String deliveryAddress,
            String email,
            String password
    ) {
        boolean passwordRequired = password != null && !password.isBlank();

        User customer = buildCustomer(
                existing.getUserId(),
                fullName,
                nic,
                contactNumber,
                deliveryAddress,
                email,
                passwordRequired ? password : existing.getPasswordHash(),
                passwordRequired,
                existing
        );

        try {
            if (userRepository.emailExistsForOtherUser(customer.getEmail(), existing.getUserId())) {
                throw new IllegalArgumentException("This email is already used by another account.");
            }
            if (userRepository.nicExistsForOtherUser(customer.getNic(), existing.getUserId())) {
                throw new IllegalArgumentException("This NIC is already used by another account.");
            }
            userRepository.updateCustomer(customer);
        } catch (SQLException ex) {
            throw new IllegalStateException("Could not update customer: " + ex.getMessage(), ex);
        }
    }

    public void deleteCustomer(int userId) {
        try {
            userRepository.deleteCustomer(userId);
        } catch (SQLException ex) {
            throw new IllegalStateException(
                    "Could not delete customer. They may have existing orders.",
                    ex
            );
        }
    }

    private User buildCustomer(
            int userId,
            String fullName,
            String nic,
            String contactNumber,
            String deliveryAddress,
            String email,
            String password,
            boolean validatePassword,
            User existing
    ) {
        fullName = safe(fullName);
        nic = safe(nic);
        contactNumber = safe(contactNumber);
        deliveryAddress = safe(deliveryAddress);
        email = safe(email);
        password = password == null ? "" : password;

        if (fullName.isEmpty()
                || nic.isEmpty()
                || contactNumber.isEmpty()
                || deliveryAddress.isEmpty()
                || email.isEmpty()) {
            throw new IllegalArgumentException("Please fill in all customer details.");
        }

        if (!email.contains("@") || !email.contains(".")) {
            throw new IllegalArgumentException("Please enter a valid email address.");
        }

        if (validatePassword) {
            if (password.isEmpty()) {
                throw new IllegalArgumentException("Password is required.");
            }
            if (password.length() < 6) {
                throw new IllegalArgumentException("Password must be at least 6 characters.");
            }
        }

        User customer = new User();
        customer.setUserId(userId);
        customer.setFullName(fullName);
        customer.setNic(nic);
        customer.setContactNumber(contactNumber);
        customer.setDeliveryAddress(deliveryAddress);
        customer.setEmail(email);
        customer.setPasswordHash(password);
        customer.setRole(UserRole.CUSTOMER);

        if (existing != null && !validatePassword) {
            customer.setPasswordHash(existing.getPasswordHash());
        }

        return customer;
    }

    private String safe(String value) {
        return value == null ? "" : value.trim();
    }
}
