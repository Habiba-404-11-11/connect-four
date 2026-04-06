package com.connect4.mavenproject10;

import java.io.*;
import java.util.*;

public class UserManager {

    private ArrayList<User> users = new ArrayList<>();
    private HashMap<String, User> userMap = new HashMap<>();
    private final String filePath = "users.dat";

    public UserManager() {
        loadUsers();
    }

    @SuppressWarnings("unchecked")
    public void loadUsers() {
        File file = new File(filePath);
        if (!file.exists()) return;

        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(file))) {
            users = (ArrayList<User>) in.readObject();

            // rebuild HashMap
            userMap.clear();
            for (User u : users) {
                userMap.put(u.getUsername(), u);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void saveUsers() {
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(filePath))) {
            out.writeObject(users);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // -------- LOGIN --------
    public User login(String username, String password) {
        User user = userMap.get(username);

        if (user != null && user.getPasswordHash().equals(password)) {
            return user;
        }
        return null;
    }

    // -------- SIGNUP --------
    public User signup(String username, String password) {
        if (userMap.containsKey(username)) {
            return null; // username already exists
        }

        User newUser = new User(username, password);
        users.add(newUser);
        userMap.put(username, newUser);
        saveUsers();
        return newUser;
    }

    // -------- SCORE UPDATE --------
    public void updateScore(User user, int score) {
        user.addScore(score);
        saveUsers();
    }
}
