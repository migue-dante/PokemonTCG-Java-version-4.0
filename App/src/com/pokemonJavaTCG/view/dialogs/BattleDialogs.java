package com.pokemonJavaTCG.view.dialogs;

import com.pokemonJavaTCG.model.cards.Attack;
import com.pokemonJavaTCG.model.cards.PokemonCard;
import java.awt.Component;
import java.util.List;
import javax.swing.JOptionPane;

public final class BattleDialogs {
    private final Component parent;

    public BattleDialogs(Component parent) {
        this.parent = parent;
    }

    public void showPreparation(String playerName) {
        showInformation("Preparación de " + playerName + ".\nQue el otro jugador no mire la pantalla.",
                "Preparación");
    }

    // Elegir un Pokémon
    public PokemonCard choosePokemon(String message, List<PokemonCard> pokemon, boolean canCancel) {
        if (pokemon.isEmpty()) {
            return null;
        }
        String[] options = pokemonOptions(pokemon, true, canCancel);
        int choice = showOptions(message, "Elegir Pokémon", options);
        while (!canCancel && choice < 0) {
            choice = showOptions(message, "Elegir Pokémon", options);
        }
        return selectedItem(pokemon, choice);
    }

    public Attack chooseAttack(PokemonCard attacker) {
        List<Attack> attacks = attacker.getAttacks();
        String[] options = attackOptions(attacks);
        int choice = showOptions("Selecciona el ataque de " + attacker.getName() + ":", "Atacar", options);
        return selectedItem(attacks, choice);
    }

    public String chooseSavedGame(List<String> savedGames) {
        if (savedGames == null || savedGames.isEmpty()) {
            return null;
        }
        Object[] options = savedGames.toArray();
        Object selected = JOptionPane.showInputDialog(
                parent,
                "Selecciona la partida guardada que deseas cargar:",
                "Cargar partida",
                JOptionPane.PLAIN_MESSAGE,
                null,
                options,
                options[0]);
        return selected != null ? selected.toString() : null;
    }

    public String askSaveGameName(String defaultName) {
        Object input = JOptionPane.showInputDialog(
                parent,
                "¿Con qué nombre quieres guardar la partida?",
                "Guardar partida",
                JOptionPane.PLAIN_MESSAGE,
                null,
                null,
                defaultName);
        return input != null ? input.toString().trim() : null;
    }

    public boolean confirmOverwriteSave(String fileName) {
        return confirm("Ya existe una partida guardada llamada '" + fileName
                + "'.\n¿Deseas sobrescribirla?", "Sobrescribir partida");
    }

    public boolean confirmBenchSelection(String pokemonName) {
        return confirm("¿Deseas seleccionar a " + pokemonName + " para ponerlo en la banca?", "Banca");
    }

    public boolean confirmCard(String cardName) {
        return confirm("¿Deseas usar " + cardName + "?", "Usar carta");
    }

    public void showEvolutionInstructions() {
        showInformation("Selecciona un Pokémon de tu equipo para evolucionarlo.", "Evolucionar");
    }

    public void showEvolution(String pokemonName, String evolutionName) {
        showInformation("¡" + pokemonName + " evolucionó a " + evolutionName + "!", "Evolución");
    }

    public void showMessage(String message) {
        showInformation(message, "Pokémon TCG");
    }

    public void showWarning(String message) {
        JOptionPane.showMessageDialog(parent, message, "Aviso", JOptionPane.WARNING_MESSAGE);
    }

    private void showInformation(String message, String title) {
        JOptionPane.showMessageDialog(parent, message, title, JOptionPane.INFORMATION_MESSAGE);
    }

    private boolean confirm(String message, String title) {
        return JOptionPane.showConfirmDialog(parent, message, title, JOptionPane.YES_NO_OPTION)
                == JOptionPane.YES_OPTION;
    }

    private int showOptions(String message, String title, String[] options) {
        return JOptionPane.showOptionDialog(parent, message, title, JOptionPane.DEFAULT_OPTION,
                JOptionPane.PLAIN_MESSAGE, null, options, options[0]);
    }

    static String[] pokemonOptions(List<PokemonCard> pokemon, boolean showHealth, boolean allowFinish) {
        int optionCount = pokemon.size();
        if (allowFinish) {
            optionCount++;
        }
        String[] options = new String[optionCount];
        for (int i = 0; i < pokemon.size(); i++) {
            PokemonCard card = pokemon.get(i);
            options[i] = card.getName();
            if (showHealth) {
                options[i] += " (" + card.getHealthPoints() + " PS)";
            }
        }
        if (allowFinish) {
            options[options.length - 1] = "Ninguno";
        }
        return options;
    }

    static String[] attackOptions(List<Attack> attacks) {
        String[] options = new String[attacks.size()];
        for (int i = 0; i < attacks.size(); i++) {
            Attack attack = attacks.get(i);
            options[i] = attack.getName() + " (" + attack.getBaseDamage() + " de daño - Costo: "
                    + attack.getEnergyCost() + ")";
        }
        return options;
    }

    static <T> T selectedItem(List<T> items, int choice) {
        if (choice >= 0 && choice < items.size()) {
            return items.get(choice);
        }
        return null;
    }
}
