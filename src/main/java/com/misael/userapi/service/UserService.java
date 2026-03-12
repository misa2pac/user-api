package com.misael.userapi.service;

import com.misael.userapi.model.User;
import com.misael.userapi.repository.UserRepository;
import com.misael.userapi.util.AesUtil;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

public class UserService {
    private final UserRepository userRepository;

    public UserService() {
        this.userRepository = new UserRepository();
    }

    public List<User> getAllUsers(String sortedBy, String filter) {

        List<User> users = new ArrayList<>(userRepository.getAllUsers());

        if (filter != null && !filter.isBlank()) {

            String normalizedFilter = filter.replace("+", " ").trim();

            String[] parts = normalizedFilter.split("\\s+", 3);

            if (parts.length == 3) {

                String field = parts[0];
                String operator = parts[1];
                String value = parts[2];

                Map<String, Function<User, String>> fieldExtractors = Map.of(
                        "email", User::getEmail,
                        "name", User::getName,
                        "phone", User::getPhone,
                        "tax_id", User::getTaxId,
                        "created_at", User::getCreatedAt,
                        "id", u -> u.getId() != null ? u.getId().toString() : ""
                );

                Function<User, String> extractor = fieldExtractors.get(field);

                if (extractor != null) {

                    users = users.stream()
                            .filter(user -> {

                                String fieldValue = Optional.ofNullable(extractor.apply(user)).orElse("");

                                return switch (operator) {
                                    case "co" -> fieldValue.contains(value);
                                    case "eq" -> fieldValue.equals(value);
                                    case "sw" -> fieldValue.startsWith(value);
                                    case "ew" -> fieldValue.endsWith(value);
                                    default -> false;
                                };

                            })
                            .collect(Collectors.toCollection(ArrayList::new));
                }
            }
        }

        if (sortedBy != null && !sortedBy.isBlank()) {

            Map<String, Comparator<User>> cases = Map.of(
                    "email", Comparator.comparing(User::getEmail, Comparator.nullsLast(String::compareTo)),
                    "name", Comparator.comparing(User::getName, Comparator.nullsLast(String::compareTo)),
                    "phone", Comparator.comparing(User::getPhone, Comparator.nullsLast(String::compareTo)),
                    "tax_id", Comparator.comparing(User::getTaxId, Comparator.nullsLast(String::compareTo)),
                    "created_at", Comparator.comparing(User::getCreatedAt, Comparator.nullsLast(String::compareTo)),
                    "id", Comparator.comparing(
                            u -> u.getId() != null ? u.getId().toString() : "",
                            Comparator.nullsLast(String::compareTo)
                    )
            );

            Comparator<User> comparator = cases.get(sortedBy);

            if (comparator != null) {
                users.sort(comparator);
            }
        }

        return users;
    }

    public User getUserById(UUID id){
        return userRepository.findById(id);
    }

    public User createUser(User user){
        user.setId(UUID.randomUUID());
        validateTaxId(user.getTaxId(), null);
        validatePhone(user.getPhone());
        ensureUniqueTaxId(user.getTaxId());
        user.setPassword(AesUtil.encrypt(user.getPassword()));
        user.setCreatedAt(generateTimestamp());
        userRepository.save(user);

        return user;
    }

    private void ensureUniqueTaxId(String taxId) {
        boolean exists = userRepository.getAllUsers().stream().anyMatch(u -> u.getTaxId() != null && u.getTaxId().equals(taxId));

        if(exists){
            throw new IllegalArgumentException("tax_id must be unique");
        }
    }

    private void validatePhone(String phone) {
        String digits = phone.replaceAll("\\D", "");
        if(digits.length() < 10 || digits.length() > 13){
            throw new IllegalArgumentException("Invalid phone number");
        }
    }

    private void validateTaxId(String taxId, Object o) {
        String regex = "^[A-Z]{4}[0-9]{6}[A-Z0-9]{3}$";
        if(!taxId.matches(regex)){
            throw new IllegalArgumentException("Invalid RFC foremat");
        }
    }

    private String generateTimestamp() {
        ZoneId zone = ZoneId.of("Indian/Antananarivo");
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");

        return LocalDateTime.now(zone).format(formatter);
    }

    public void deleteUser(UUID id){
        userRepository.delete(id);
    }

    public User updateUser(UUID id, User updatedUser) {

        User existingUser = userRepository.findById(id);

        if (existingUser == null) {
            return null;
        }

        if (updatedUser.getEmail() != null) {
            existingUser.setEmail(updatedUser.getEmail());
        }

        if (updatedUser.getName() != null) {
            existingUser.setName(updatedUser.getName());
        }

        if (updatedUser.getPhone() != null) {
            existingUser.setPhone(updatedUser.getPhone());
        }

        if (updatedUser.getPassword() != null) {
            existingUser.setPassword(updatedUser.getPassword());
        }

        if (updatedUser.getTaxId() != null) {
            existingUser.setTaxId(updatedUser.getTaxId());
        }

        if (updatedUser.getAddresses() != null) {
            existingUser.setAddresses(updatedUser.getAddresses());
        }

        return existingUser;
    }

    public User login(String taxId, String password){
        Optional<User> userOpt = userRepository.getAllUsers().stream().filter(u -> taxId.equals(u.getTaxId())).findFirst();

        if(userOpt.isEmpty()){
            throw new IllegalArgumentException("Invalid credentials");
        }

        User user = userOpt.get();

        String encryptedPassword = AesUtil.encrypt(password);

        if(!encryptedPassword.equals(user.getPassword())){
            throw new IllegalArgumentException("Invalid credentials");
        }

        return user;

    }
}
