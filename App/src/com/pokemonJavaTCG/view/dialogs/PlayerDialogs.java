package com.pokemonJavaTCG.view.dialogs;

import java.awt.Component;
import javax.swing.JOptionPane;

public final class PlayerDialogs {
    private PlayerDialogs() {
    }

    public static void showMissingPlayerData(Component parent) {
        JOptionPane.showMessageDialog(parent, "Debe ingresar el nombre y seleccionar un deck.",
                "Advertencia", JOptionPane.WARNING_MESSAGE);
    }

    public static void showForbiddenChar(Component parent) {
        JOptionPane.showMessageDialog(parent, "El nombre no puede tener el caracter ;",
                "Advertencia", JOptionPane.WARNING_MESSAGE);
    }

    public static void showDuplicatePlayerName(Component parent) {
        JOptionPane.showMessageDialog(parent, "Ese nombre ya lo usa el jugador 1. Elige otro nombre.",
                "Advertencia", JOptionPane.WARNING_MESSAGE);
    }
}
