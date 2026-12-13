package com.pokemonJavaTCG.model.persistence;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class DeckRepository {

    private final String filePath;

    public DeckRepository(String filePath) {
        this.filePath = filePath;
    }

    // lee todas las lineas
    private List<String> readLines() {
        List<String> lines = new ArrayList<>();
        File file = new File(filePath);
        if (!file.exists()) {
            return lines;
        }
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (!line.isBlank()) {
                    lines.add(line);
                }
            }
        } catch (IOException e) {
            System.out.println("Error leyendo mazos: " + e.getMessage());
        }
        return lines;
    }

    // cartas del usuario
    public List<String> loadCards(String username) {
        for (String line : readLines()) {
            String[] parts = line.split(";");
            if (parts[0].equals(username)) {
                return Arrays.asList(parts[1].split(","));
            }
        }
        return new ArrayList<>();
    }

    // energias del usuario
    public List<String> loadEnergies(String username) {
        for (String line : readLines()) {
            String[] parts = line.split(";");
            if (parts[0].equals(username)) {
                return Arrays.asList(parts[2].split(","));
            }
        }
        return new ArrayList<>();
    }

    // guarda o reemplaza mazo
    public boolean saveDeck(String username, List<String> cards, List<String> energies) {
        String newLine = username + ";" + String.join(",", cards) + ";" + String.join(",", energies);
        List<String> lines = readLines();
        boolean replaced = false;
        for (int i = 0; i < lines.size(); i++) {
            if (lines.get(i).split(";")[0].equals(username)) {
                lines.set(i, newLine);
                replaced = true;
            }
        }
        if (!replaced) {
            lines.add(newLine);
        }
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath))) {
            for (String line : lines) {
                writer.write(line);
                writer.newLine();
            }
            return true;
        } catch (IOException e) {
            System.out.println("Error guardando mazo: " + e.getMessage());
            return false;
        }
    }
}