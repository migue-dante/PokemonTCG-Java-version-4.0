package com.pokemonJavaTCG.model.persistence;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import com.pokemonJavaTCG.model.battlesystem.Game;
import com.pokemonJavaTCG.model.battlesystem.Player;
import com.pokemonJavaTCG.model.cards.AbstractCard;
import com.pokemonJavaTCG.model.cards.PokemonCard;

public class GameRepository {

    private final String filePath;

    public GameRepository(String filePath) {
        this.filePath = filePath;
    }

    // guarda la partida
    public boolean saveGame(Game game) {
        if (game == null || game.isFinished()) {
            return false;
        }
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

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath, false))) {
            for (String line : lines) {
                writer.write(line);
                writer.newLine();
            }
            return true;
        } catch (IOException e) {
            System.out.println("Error guardando partida: " + e.getMessage());
            return false;
        }
    }

    // lineas de un jugador
    private void addPlayerLines(List<String> lines, Player player, int number) {
        lines.add("NAME;" + number + ";" + player.getName());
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
}