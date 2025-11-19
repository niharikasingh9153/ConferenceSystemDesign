package com.example.conferencebooking.service;

import org.springframework.stereotype.Service;
import com.example.conferencebooking.model.User;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.SneakyThrows;

import java.io.File;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class UserService {

    private final Map<String, User> usersByEmail = new HashMap<>();
    private int userCounter = 1;
    private final ObjectMapper mapper = new ObjectMapper();
    private final File file = new File("users.json"); // file to persist users

    public UserService() {
        loadUsers();
    }

    @SneakyThrows
    private void loadUsers() {
        if (file.exists()) {
            List<User> userList = mapper.readValue(file, new TypeReference<List<User>>() {});
            for (User u : userList) {
                usersByEmail.put(u.getEmail(), u);
                if (u.getId() >= userCounter) userCounter = u.getId() + 1;
            }
        }
    }

    @SneakyThrows
    private void saveUsers() {
        mapper.writerWithDefaultPrettyPrinter().writeValue(file, usersByEmail.values());
    }

    public User register(String name, String email, String password) {
        if (usersByEmail.containsKey(email)) return null;
        User user = new User(userCounter++, name, email, password);
        usersByEmail.put(email, user);
        saveUsers(); // save after registration
        return user;
    }

    public User login(String email, String password) {
        User user = usersByEmail.get(email);
        if (user != null && user.getPassword().equals(password)) return user;
        return null;
    }
}
