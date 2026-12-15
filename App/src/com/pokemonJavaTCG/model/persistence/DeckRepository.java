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
import java.util.Set;

public class DeckRepository {

    private static final Set<String> VALID_ENERGIES = Set.of("Fuego", "Agua", "Eléctrico", "Psíquico");

    private final String filePath;

    public DeckRepository(String filePath) {
        this.filePath = filePath;
    }

    // lee todas las lineas
    private List<String> readLines() throws CorruptFileException {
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
            throw new CorruptFileException("No se pudo leer: " + e.getMessage());
        }
        return lines;
    }

    // linea del usuario
    private String[] findLine(String username) throws CorruptFileException {
        for (String line : readLines()) {
            String[] parts = line.split(";", -1);
            if (parts.length != 3 || parts[0].isBlank() || !VALID_ENERGIES.contains(parts[2])) {
                throw new CorruptFileException("Linea de mazo invalida: " + line);
            }
            if (parts[0].equals(username)) {
                return parts;
            }
        }
        return null;
    }

    // tiene mazo guardado?
    public boolean hasDeck(String username) throws CorruptFileException {
        return findLine(username) != null;
    }

    // cartas del usuario
    public List<String> loadCards(String username) throws CorruptFileException {
        String[] parts = findLine(username);
        if (parts == null || parts[1].isEmpty()) {
            return new ArrayList<>();
        }
        return Arrays.asList(parts[1].split(","));
    }

    // tipo de energia del mazo
    public String loadEnergy(String username) throws CorruptFileException {
        String[] parts = findLine(username);
        if (parts == null) {
            return null;
        }
        return parts[2];
    }

    // guarda o reemplaza mazo
    public void saveDeck(String username, List<String> cards, String energy)
            throws IOException, CorruptFileException {
        String newLine = username + ";" + String.join(",", cards) + ";" + energy;
        List<String> lines = readLines();
        boolean replaced = false;
        for (int i = 0; i < lines.size(); i++) {
            String[] parts = lines.get(i).split(";", -1);
            if (parts.length != 3 || parts[0].isBlank() || !VALID_ENERGIES.contains(parts[2])) {
                throw new CorruptFileException("Linea de mazo invalida: " + lines.get(i));
            }
            if (parts[0].equals(username)) {
                lines.set(i, newLine);
                replaced = true;
            }
        }
        if (!replaced) {
            lines.add(newLine);
        }
        File file = new File(filePath);
        if (file.getParentFile() != null) {
            file.getParentFile().mkdirs();
        }
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
            for (String line : lines) {
                writer.write(line);
                writer.newLine();
            }
        }
    }
}
