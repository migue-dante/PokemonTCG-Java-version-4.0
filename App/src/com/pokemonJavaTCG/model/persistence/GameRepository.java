package com.pokemonJavaTCG.model.persistence;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

import com.pokemonJavaTCG.model.battlesystem.Deck;
import com.pokemonJavaTCG.model.battlesystem.Game;
import com.pokemonJavaTCG.model.battlesystem.Hand;
import com.pokemonJavaTCG.model.battlesystem.Player;
import com.pokemonJavaTCG.model.cards.AbstractCard;
import com.pokemonJavaTCG.model.cards.ObjectCatalog;
import com.pokemonJavaTCG.model.cards.PokemonCard;
import com.pokemonJavaTCG.model.cards.PokemonCatalog;
import com.pokemonJavaTCG.model.cards.TrainerCatalog;

public class GameRepository {

    private static final Set<String> VALID_DECK_TYPES = Set.of("Fuego", "Agua", "Eléctrico", "Psíquico");
    private static final Set<String> VALID_TAGS = Set.of(
            "TURN", "CURRENT", "POINTS", "NAME", "DECKTYPE", "ENERGY", "FLAGS", "HAND", "DECK", "DISCARD", "ACTIVE", "BENCH");

    private final String filePath;

    public GameRepository(String filePath) {
        this.filePath = filePath;
    }

    // guarda la partida en el archivo por defecto
    public void saveGame(Game game) throws IOException {
        saveToFile(game, new File(filePath));
    }

    // guarda la partida con el nombre indicado en la carpeta de guardado
    public String saveGame(Game game, String fileName) throws IOException {
        String normalized = normalizeFileName(fileName);
        if (normalized == null) {
            throw new IllegalArgumentException("Nombre de archivo invalido.");
        }
        File dir = new File(filePath).getParentFile();
        File target = dir != null ? new File(dir, normalized) : new File(normalized);
        saveToFile(game, target);
        return target.getPath();
    }

    // valida y normaliza el nombre de guardado (sin rutas ni caracteres prohibidos)
    public String normalizeFileName(String rawName) {
        if (rawName == null) {
            return null;
        }
        String clean = rawName.trim();
        if (clean.endsWith(".txt")) {
            clean = clean.substring(0, clean.length() - 4).trim();
        }
        if (clean.isEmpty() || !clean.matches("[a-zA-Z0-9_\\- ]+")) {
            return null;
        }
        clean = clean.replaceAll("\\s+", "_");
        return clean + ".txt";
    }

    // escribe la partida en un archivo concreto
    private void saveToFile(Game game, File file) throws IOException {
        Player one = game.getPlayerOne();
        Player two = game.getPlayerTwo();

        List<String> lines = new ArrayList<>();
        lines.add("TURN;" + game.getTurnNumber());
        if (game.getCurrentPlayer() == one) {
            lines.add("CURRENT;1");
        } else {
            lines.add("CURRENT;2");
        }
        lines.add("POINTS;" + one.getPrizePoints() + ";" + two.getPrizePoints());
        addPlayerLines(lines, one, 1);
        addPlayerLines(lines, two, 2);

        if (file.getParentFile() != null) {
            file.getParentFile().mkdirs();
        }
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(file, false))) {
            for (String line : lines) {
                writer.write(line);
                writer.newLine();
            }
        }
    }

    // lineas de un jugador
    private void addPlayerLines(List<String> lines, Player player, int number) {
        lines.add("NAME;" + number + ";" + player.getName());
        lines.add("DECKTYPE;" + number + ";" + player.getDeckType());
        lines.add("ENERGY;" + number + ";" + player.getAvailableEnergy());
        lines.add("FLAGS;" + number + ";" + player.hasAttacked() + ";" + player.hasPlayedTrainer()
                + ";" + player.isActiveRetreatCostReduced() + ";" + player.getTurnsStarted());
        lines.add("HAND;" + number + ";" + joinNames(player.getHand().getCards()));
        lines.add("DECK;" + number + ";" + joinNames(player.getDeck().getCards()));
        lines.add("DISCARD;" + number + ";" + joinNames(player.getDiscardPile()));
        if (player.getActivePokemon() != null) {
            lines.add("ACTIVE;" + number + ";" + pokemonData(player, player.getActivePokemon()));
        }
        for (PokemonCard pokemon : player.getBank()) {
            lines.add("BENCH;" + number + ";" + pokemonData(player, pokemon));
        }
    }

    // nombres separados por coma
    private String joinNames(List<AbstractCard> cards) {
        List<String> names = new ArrayList<>();
        for (AbstractCard card : cards) {
            names.add(card.getName());
        }
        return String.join(",", names);
    }

    // nombre, vida, energia y elegibilidad para evolucionar
    private String pokemonData(Player player, PokemonCard pokemon) {
        return pokemon.getName() + ";" + pokemon.getHealthPoints() + ";" + pokemon.getAttachedEnergy()
                + ";" + player.isEligibleToEvolve(pokemon);
    }

    // hay partida guardada?
    public boolean hasSavedGame() {
        return !listSavedGames().isEmpty();
    }

    // existe una partida con ese nombre?
    public boolean existsSavedGame(String fileName) {
        String normalized = normalizeFileName(fileName);
        if (normalized == null) {
            return false;
        }
        File dir = new File(filePath).getParentFile();
        File target = dir != null ? new File(dir, normalized) : new File(normalized);
        return target.exists();
    }

    // lista partidas .txt ordenadas en la carpeta de guardado
    public List<String> listSavedGames() {
        Set<String> names = new TreeSet<>();
        File dir = new File(filePath).getParentFile();
        if (dir != null && dir.isDirectory()) {
            File[] files = dir.listFiles();
            if (files != null) {
                for (File file : files) {
                    if (file.isFile() && file.getName().endsWith(".txt")) {
                        names.add(file.getName());
                    }
                }
            }
        }
        return new ArrayList<>(names);
    }

    // carga la partida por defecto
    public Game loadGame() throws SaveGameNotFoundException, CorruptFileException {
        return loadFromFile(new File(filePath));
    }

    // carga una partida especifica dentro de la carpeta de guardado
    public Game loadGame(String fileName) throws SaveGameNotFoundException, CorruptFileException {
        File dir = new File(filePath).getParentFile();
        File target = dir != null ? new File(dir, fileName) : new File(fileName);
        return loadFromFile(target);
    }

    // carga una partida desde un archivo
    private Game loadFromFile(File file) throws SaveGameNotFoundException, CorruptFileException {
        if (!file.exists()) {
            throw new SaveGameNotFoundException("No hay partida guardada");
        }
        List<String[]> rows = readRows(file);

        int turn = -1;
        String current = null;
        int pointsOne = -1;
        int pointsTwo = -1;
        for (String[] parts : rows) {
            if (!VALID_TAGS.contains(parts[0])) {
                throw new CorruptFileException("Etiqueta desconocida: " + parts[0]);
            }
            switch (parts[0]) {
                case "TURN":
                    checkLength(parts, 2);
                    turn = parseNumber(parts[1]);
                    break;
                case "CURRENT":
                    checkLength(parts, 2);
                    current = parts[1];
                    break;
                case "POINTS":
                    checkLength(parts, 3);
                    pointsOne = parseNumber(parts[1]);
                    pointsTwo = parseNumber(parts[2]);
                    break;
                default:
                    if (parts.length < 3 || (!"1".equals(parts[1]) && !"2".equals(parts[1]))) {
                        throw new CorruptFileException("Numero de jugador invalido: " + String.join(";", parts));
                    }
                    break;
            }
        }
        if (turn < 1 || turn > Short.MAX_VALUE) {
            throw new CorruptFileException("Turno invalido: " + turn);
        }
        if (!"1".equals(current) && !"2".equals(current)) {
            throw new CorruptFileException("Jugador actual invalido");
        }
        if (pointsOne < 0 || pointsOne >= 3 || pointsTwo < 0 || pointsTwo >= 3) {
            throw new CorruptFileException("Puntos de premio invalidos");
        }

        Player one = buildPlayer(rows, "1");
        Player two = buildPlayer(rows, "2");
        one.setPrizePoints((byte) pointsOne);
        two.setPrizePoints((byte) pointsTwo);

        Game game = new Game(one, two);
        game.setTurnNumber((short) turn);
        Player currentPlayer = current.equals("1") ? one : two;
        game.setCurrentPlayer(currentPlayer);
        currentPlayer.setCanAttackThisTurn(turn > 1);
        return game;
    }

    // lee y parte lineas
    private List<String[]> readRows(File file) throws CorruptFileException {
        List<String[]> rows = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (!line.isBlank()) {
                    rows.add(line.split(";", -1));
                }
            }
        } catch (IOException e) {
            throw new CorruptFileException("No se pudo leer: " + e.getMessage());
        }
        return rows;
    }

    // arma un jugador
    private Player buildPlayer(List<String[]> rows, String number) throws CorruptFileException {
        String name = null;
        String deckType = null;
        byte energy = 0;
        boolean hasEnergy = false;
        boolean attacked = false;
        boolean playedTrainer = false;
        boolean retreatReduced = false;
        byte turnsStarted = 0;
        boolean hasFlags = false;
        ArrayList<AbstractCard> hand = new ArrayList<>();
        boolean hasHand = false;
        ArrayList<AbstractCard> deck = new ArrayList<>();
        boolean hasDeck = false;
        ArrayList<AbstractCard> discard = new ArrayList<>();
        PokemonCard active = null;
        ArrayList<PokemonCard> bench = new ArrayList<>();
        List<PokemonCard> eligibleToEvolve = new ArrayList<>();

        for (String[] parts : rows) {
            if (parts.length < 3 || !parts[1].equals(number)) {
                continue;
            }
            switch (parts[0]) {
                case "NAME":
                    checkLength(parts, 3);
                    name = parts[2];
                    break;
                case "DECKTYPE":
                    checkLength(parts, 3);
                    deckType = parts[2];
                    break;
                case "ENERGY":
                    checkLength(parts, 3);
                    int parsedEnergy = parseNumber(parts[2]);
                    if (parsedEnergy < 0 || parsedEnergy > Byte.MAX_VALUE) {
                        throw new CorruptFileException("Energia disponible invalida: " + parsedEnergy);
                    }
                    energy = (byte) parsedEnergy;
                    hasEnergy = true;
                    break;
                case "FLAGS":
                    checkLength(parts, 6);
                    attacked = parseBoolean(parts[2]);
                    playedTrainer = parseBoolean(parts[3]);
                    retreatReduced = parseBoolean(parts[4]);
                    int parsedTurns = parseNumber(parts[5]);
                    if (parsedTurns < 0 || parsedTurns > Byte.MAX_VALUE) {
                        throw new CorruptFileException("Turnos iniciados invalidos: " + parsedTurns);
                    }
                    turnsStarted = (byte) parsedTurns;
                    hasFlags = true;
                    break;
                case "HAND":
                    checkLength(parts, 3);
                    hand = makeCards(parts[2]);
                    hasHand = true;
                    break;
                case "DECK":
                    checkLength(parts, 3);
                    deck = makeCards(parts[2]);
                    hasDeck = true;
                    break;
                case "DISCARD":
                    checkLength(parts, 3);
                    discard = makeCards(parts[2]);
                    break;
                case "ACTIVE":
                    if (active != null) {
                        throw new CorruptFileException("Jugador " + number + " tiene mas de un pokemon activo");
                    }
                    active = makePokemon(parts, eligibleToEvolve);
                    break;
                case "BENCH":
                    if (bench.size() >= 2) {
                        throw new CorruptFileException("Jugador " + number + " tiene mas de 2 pokemon en la banca");
                    }
                    bench.add(makePokemon(parts, eligibleToEvolve));
                    break;
                default:
                    break;
            }
        }
        if (name == null || name.isBlank()) {
            throw new CorruptFileException("Falta el jugador " + number);
        }
        if (deckType == null || !VALID_DECK_TYPES.contains(deckType)) {
            throw new CorruptFileException("Tipo de mazo invalido para jugador " + number + ": " + deckType);
        }
        if (active == null) {
            throw new CorruptFileException("Jugador " + number + " sin pokemon activo");
        }
        if (!hasEnergy || !hasFlags || !hasHand || !hasDeck) {
            throw new CorruptFileException("Faltan datos obligatorios del jugador " + number);
        }

        Player player = new Player(name, new Deck(deck), new Hand(hand), bench, active, (byte) 0, energy);
        player.setHasAttacked(attacked);
        player.setHasPlayedTrainer(playedTrainer);
        player.setActiveRetreatCostReduced(retreatReduced);
        player.setTurnsStarted(turnsStarted);
        player.setDeckType(deckType);
        player.setDiscardPile(discard);
        for (PokemonCard eligible : eligibleToEvolve) {
            player.markEligibleToEvolve(eligible);
        }
        return player;
    }

    // lista de cartas
    private ArrayList<AbstractCard> makeCards(String text) throws CorruptFileException {
        ArrayList<AbstractCard> cards = new ArrayList<>();
        if (text.isEmpty()) {
            return cards;
        }
        for (String name : text.split(",")) {
            cards.add(makeCard(name));
        }
        return cards;
    }

    // busca en los catalogos
    private AbstractCard makeCard(String name) throws CorruptFileException {
        AbstractCard card = PokemonCatalog.createCardByName(name);
        if (card == null) {
            card = ObjectCatalog.createCardByName(name);
        }
        if (card == null) {
            card = TrainerCatalog.createCardByName(name);
        }
        if (card == null) {
            throw new CorruptFileException("Carta desconocida: " + name);
        }
        return card;
    }

    // pokemon con vida, energia y elegibilidad para evolucionar
    private PokemonCard makePokemon(String[] parts, List<PokemonCard> eligibleToEvolve) throws CorruptFileException {
        checkLength(parts, 6);
        AbstractCard card = makeCard(parts[2]);
        if (!(card instanceof PokemonCard)) {
            throw new CorruptFileException(parts[2] + " no es pokemon");
        }
        PokemonCard pokemon = (PokemonCard) card;
        int health = parseNumber(parts[3]);
        if (health <= 0 || health > pokemon.getMaxHealthPoints()) {
            throw new CorruptFileException("Vida invalida: " + health);
        }
        int attachedEnergy = parseNumber(parts[4]);
        if (attachedEnergy < 0 || attachedEnergy > Byte.MAX_VALUE) {
            throw new CorruptFileException("Energia adjunta invalida: " + attachedEnergy);
        }
        boolean canEvolve = parseBoolean(parts[5]);
        pokemon.receiveDamage((short) (pokemon.getMaxHealthPoints() - health));
        pokemon.setAttachedEnergy((byte) attachedEnergy);
        if (canEvolve) {
            eligibleToEvolve.add(pokemon);
        }
        return pokemon;
    }

    // texto a booleano estricto
    private boolean parseBoolean(String text) throws CorruptFileException {
        if ("true".equals(text)) {
            return true;
        }
        if ("false".equals(text)) {
            return false;
        }
        throw new CorruptFileException("Valor booleano invalido: " + text);
    }

    // texto a numero
    private int parseNumber(String text) throws CorruptFileException {
        try {
            return Integer.parseInt(text);
        } catch (NumberFormatException e) {
            throw new CorruptFileException("No es numero: " + text);
        }
    }

    // revisa cantidad de campos
    private void checkLength(String[] parts, int expected) throws CorruptFileException {
        if (parts.length != expected) {
            throw new CorruptFileException("Linea mal formada: " + String.join(";", parts));
        }
    }
}

