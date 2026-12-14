package com.pokemonJavaTCG.model.persistence;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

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

    private final String filePath;

    public GameRepository(String filePath) {
        this.filePath = filePath;
    }

    // guarda la partida
    public void saveGame(Game game) throws IOException {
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

        File file = new File(filePath);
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
        lines.add("FLAGS;" + number + ";" + player.hasAttacked() + ";" + player.hasPlayedTrainer());
        lines.add("HAND;" + number + ";" + joinNames(player.getHand().getCards()));
        lines.add("DECK;" + number + ";" + joinNames(player.getDeck().getCards()));
        if (player.getActivePokemon() != null) {
            lines.add("ACTIVE;" + number + ";" + pokemonData(player.getActivePokemon()));
        }
        for (PokemonCard pokemon : player.getBank()) {
            lines.add("BENCH;" + number + ";" + pokemonData(pokemon));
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

    // nombre, vida y energia
    private String pokemonData(PokemonCard pokemon) {
        return pokemon.getName() + ";" + pokemon.getHealthPoints() + ";" + pokemon.getAttachedEnergy();
    }

    // hay partida guardada?
    public boolean hasSavedGame() {
        return new File(filePath).exists();
    }

    // carga la partida
    public Game loadGame() throws SaveGameNotFoundException, CorruptFileException {
        File file = new File(filePath);
        if (!file.exists()) {
            throw new SaveGameNotFoundException("No hay partida guardada");
        }
        List<String[]> rows = readRows(file);

        short turn = -1;
        String current = null;
        byte pointsOne = 0;
        byte pointsTwo = 0;
        for (String[] parts : rows) {
            switch (parts[0]) {
                case "TURN":
                    checkLength(parts, 2);
                    turn = (short) parseNumber(parts[1]);
                    break;
                case "CURRENT":
                    checkLength(parts, 2);
                    current = parts[1];
                    break;
                case "POINTS":
                    checkLength(parts, 3);
                    pointsOne = (byte) parseNumber(parts[1]);
                    pointsTwo = (byte) parseNumber(parts[2]);
                    break;
                default:
                    break;
            }
        }
        if (turn < 0) {
            throw new CorruptFileException("Falta el turno");
        }
        if (!"1".equals(current) && !"2".equals(current)) {
            throw new CorruptFileException("Jugador actual invalido");
        }

        Player one = buildPlayer(rows, "1");
        Player two = buildPlayer(rows, "2");
        one.setPrizePoints(pointsOne);
        two.setPrizePoints(pointsTwo);

        Game game = new Game(one, two);
        game.setTurnNumber(turn);
        Player currentPlayer = two;
        Player other = one;
        if (current.equals("1")) {
            currentPlayer = one;
            other = two;
        }
        game.setCurrentPlayer(currentPlayer);

        // turnos jugados por cada uno
        currentPlayer.setTurnsStarted((byte) Math.min(2, (turn + 1) / 2));
        other.setTurnsStarted((byte) Math.min(2, turn / 2));
        currentPlayer.setCanAttackThisTurn(turn > 1);
        currentPlayer.refreshEligibleToEvolve();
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
        boolean attacked = false;
        boolean playedTrainer = false;
        ArrayList<AbstractCard> hand = new ArrayList<>();
        ArrayList<AbstractCard> deck = new ArrayList<>();
        PokemonCard active = null;
        ArrayList<PokemonCard> bench = new ArrayList<>();

        for (String[] parts : rows) {
            if (parts.length < 3 || !parts[1].equals(number)) {
                continue;
            }
            switch (parts[0]) {
                case "NAME":
                    name = parts[2];
                    break;
                case "DECKTYPE":
                    deckType = parts[2];
                    break;
                case "ENERGY":
                    energy = (byte) parseNumber(parts[2]);
                    break;
                case "FLAGS":
                    checkLength(parts, 4);
                    attacked = Boolean.parseBoolean(parts[2]);
                    playedTrainer = Boolean.parseBoolean(parts[3]);
                    break;
                case "HAND":
                    hand = makeCards(parts[2]);
                    break;
                case "DECK":
                    deck = makeCards(parts[2]);
                    break;
                case "ACTIVE":
                    active = makePokemon(parts);
                    break;
                case "BENCH":
                    bench.add(makePokemon(parts));
                    break;
                default:
                    break;
            }
        }
        if (name == null) {
            throw new CorruptFileException("Falta el jugador " + number);
        }
        if (active == null) {
            throw new CorruptFileException("Jugador " + number + " sin pokemon activo");
        }

        Player player = new Player(name, new Deck(deck), new Hand(hand), bench, active, (byte) 0, energy);
        player.setHasAttacked(attacked);
        player.setHasPlayedTrainer(playedTrainer);
        player.setDeckType(deckType);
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

    // pokemon con vida y energia
    private PokemonCard makePokemon(String[] parts) throws CorruptFileException {
        checkLength(parts, 5);
        AbstractCard card = makeCard(parts[2]);
        if (!(card instanceof PokemonCard)) {
            throw new CorruptFileException(parts[2] + " no es pokemon");
        }
        PokemonCard pokemon = (PokemonCard) card;
        int health = parseNumber(parts[3]);
        if (health <= 0 || health > pokemon.getMaxHealthPoints()) {
            throw new CorruptFileException("Vida invalida: " + health);
        }
        pokemon.receiveDamage((short) (pokemon.getMaxHealthPoints() - health));
        pokemon.setAttachedEnergy((byte) parseNumber(parts[4]));
        return pokemon;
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

