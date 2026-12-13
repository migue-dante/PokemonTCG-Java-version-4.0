package com.pokemonJavaTCG.model.persistence;

public class User {

    private final String username;
    private final String password;

    public User(String username, String password) {
        this.username = username;
        this.password = password;
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }

    // formato para el csv
    public String toCsvLine() {
        return username + ";" + password;
    }

    // crea un User desde una linea
    public static User fromCsvLine(String line) throws CorruptFileException {
        String[] parts = line.split(";");
        if (parts.length != 2) {
            throw new CorruptFileException("Linea invalida: " + line);
        }
        return new User(parts[0], parts[1]);
    }
}