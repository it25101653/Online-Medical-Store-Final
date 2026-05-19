package com.example.medicalstore.user;

import org.springframework.stereotype.Service;
import java.io.*;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class UserService {

    private static final String FILE = "data/users.txt";

    public List<User> getAllUsers() {
        List<User> users = new ArrayList<>();
        File f = new File(FILE);
        if (!f.exists()) return users;
        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String line;
            while ((line = br.readLine()) != null)
                if (!line.trim().isEmpty())
                    users.add(User.fromFileString(line.trim()));
        } catch (IOException e) { e.printStackTrace(); }
        return users;
    }

    public void register(Customer c) {
        validateUser(c.getEmail(), c.getPassword(), c.getName(),
                c.getAge(), c.getAddress());
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(FILE, true))) {
            bw.write(c.toFileString());
            bw.newLine();
        } catch (IOException e) { e.printStackTrace(); }
    }

    public User login(String email, String password) {
        return getAllUsers().stream()
                .filter(u -> u.getEmail().equals(email)
                        && u.getPassword().equals(password))
                .findFirst().orElse(null);
    }

    public User findById(String userId) {
        return getAllUsers().stream()
                .filter(u -> u.getUserId().equals(userId))
                .findFirst().orElse(null);
    }

    public void update(String userId, String name, String email,
                       int age, String address,
                       String disabilities, String chronicIllnesses) {
        List<User> users = getAllUsers();
        for (User u : users)
            if (u.getUserId().equals(userId)) {
                u.setName(name);
                u.setEmail(email);
                u.setAge(age);
                u.setAddress(address);
                u.setDisabilities(disabilities);
                u.setChronicIllnesses(chronicIllnesses);
            }
        saveAll(users);
    }

    public void delete(String userId) {
        List<User> remaining = getAllUsers().stream()
                .filter(u -> !u.getUserId().equals(userId))
                .collect(Collectors.toList());
        saveAll(remaining);
    }

    private void saveAll(List<User> users) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(FILE, false))) {
            for (User u : users) {
                bw.write(u.toFileString());
                bw.newLine();
            }
        } catch (IOException e) { e.printStackTrace(); }
    }

    public String generateId() {
        return "USR" + System.currentTimeMillis();
    }

    public boolean emailExists(String email) {
        return getAllUsers().stream()
                .anyMatch(u -> u.getEmail().equalsIgnoreCase(email));
    }

    private void validateUser(String email, String password,
                              String name, int age, String address) {
        if (name == null || name.trim().isEmpty())
            throw new IllegalArgumentException("Name cannot be empty.");
        if (email == null || !email.contains("@"))
            throw new IllegalArgumentException("Invalid email address.");
        if (password == null || password.length() < 6)
            throw new IllegalArgumentException("Password must be at least 6 characters.");
        if (age <= 0 || age > 120)
            throw new IllegalArgumentException("Please enter a valid age.");
        if (address == null || address.trim().isEmpty())
            throw new IllegalArgumentException("Address cannot be empty.");
        if (emailExists(email))
            throw new IllegalArgumentException("An account with this email already exists.");
    }
}