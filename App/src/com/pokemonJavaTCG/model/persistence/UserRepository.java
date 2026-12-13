package com.pokemonJavaTCG.model.persistence;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class UserRepository {

    private final String filePath;

    public UserRepository(String filePath) {
        this.filePath = filePath;
    }

    // lee todos los usuarios
    public List<User> loadUsers() {
        List<User> users = new ArrayList<>();
        File file = new File(filePath);
        if (!file.exists()) {
            return users;
        }
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (!line.isBlank()) {
                    try {
                        users.add(User.fromCsvLine(line));
                    } catch (CorruptFileException e) {
                        System.out.println("Se salto: " + e.getMessage());
                    }
                }
            }
        } catch (IOException e) {
            System.out.println("Error leyendo usuarios: " + e.getMessage());
        }
        return users;
    }

    // nombre ya tomado?
    public boolean exists(String username) {
        for (User u : loadUsers()) {
            if (u.getUsername().equals(username)) {
                return true;
            }
        }
        return false;
    }

    // guarda usuario nuevo
    public boolean register(User user) {
        if (exists(user.getUsername())) {
            return false;
        }
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath, true))) {
            writer.write(user.toCsvLine());
            writer.newLine();
            return true;
        } catch (IOException e) {
            System.out.println("Error guardando usuario: " + e.getMessage());
            return false;
        }
    }

    // valida usuario y clave
    public boolean login(String username, String password) {
        for (User u : loadUsers()) {
            if (u.getUsername().equals(username) && u.getPassword().equals(password)) {
                return true;
            }
        }
        return false;
    }
}

