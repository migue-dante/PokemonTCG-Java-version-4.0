
package com.pokemonJavaTCG.view.panels;

import com.pokemonJavaTCG.util.ResourceManager;
import com.pokemonJavaTCG.view.GuiView;
import com.pokemonJavaTCG.view.audio.BackgroundMusic;
import com.pokemonJavaTCG.view.components.StarterPokeball;
import java.awt.Color;
import java.awt.LayoutManager;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;

public class MainMenu extends JPanel {
    private JPanel whitePanel;
    private JLabel logoLabel;
    private JButton btnQuickMatch;
    private JButton btnTutorial;
    private JButton btnLoad;
    private JButton btnExit;
    private GuiView view;

    public MainMenu(GuiView view) {
        this.view = view;
        this.initComponents();
        BackgroundMusic.playIntro();
    }

    private void initComponents() {
        this.setBackground(new Color(14, 76, 117));
        this.setLayout((LayoutManager)null);
        this.whitePanel = new JPanel();
        this.whitePanel.setBackground(Color.WHITE);
        this.whitePanel.setBounds(0, 0, 400, 500);
        this.add(this.whitePanel);
        this.logoLabel = new JLabel();
        this.logoLabel.setIcon(ResourceManager.loadIcon("/images/windowsAccessories/logo.png", 500, 200));
        this.logoLabel.setHorizontalAlignment(0);
        this.logoLabel.setBounds(150, 30, 500, 200);
        this.add(this.logoLabel);
        this.setComponentZOrder(this.logoLabel, 0);
        this.btnQuickMatch = new JButton("Partida Rapida");
        this.btnQuickMatch.setBounds(300, 240, 200, 40);
        this.add(this.btnQuickMatch);
        this.setComponentZOrder(this.btnQuickMatch, 0);
        this.btnTutorial = new JButton("Tutorial");
        this.btnTutorial.setBounds(300, 290, 200, 40);
        this.add(this.btnTutorial);
        this.setComponentZOrder(this.btnTutorial, 0);
        this.btnLoad = new JButton("Cargar partida");
        this.btnLoad.setBounds(300, 340, 200, 40);
        this.add(this.btnLoad);
        this.setComponentZOrder(this.btnLoad, 0);
        this.btnExit = new JButton("Salir al escritorio");
        this.btnExit.setBounds(300, 390, 200, 40);
        this.add(this.btnExit);
        this.setComponentZOrder(this.btnExit, 0);
        List<StarterPokeball> starters = new ArrayList<>();
        starters.add(new StarterPokeball("Bulbasaur", "/images/pokemons/grass/bulbasaur.png",
                "/audio/screams/001bulbasaur.wav"));
        starters.add(new StarterPokeball("Charmander", "/images/pokemons/fire/charmander.png",
                "/audio/screams/004charmander.wav"));
        starters.add(new StarterPokeball("Squirtle", "/images/pokemons/water/squirtle.png",
                "/audio/screams/007squirtle.wav"));
        Collections.shuffle(starters);
        for (int i = 0; i < starters.size(); i++) {
            StarterPokeball starter = starters.get(i);
            starter.setBounds(630 + i * 50, 430, 40, 40);
            add(starter);
            setComponentZOrder(starter, 0);
        }
        this.btnExit.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                System.exit(0);
            }
        });
        this.btnQuickMatch.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                view.startPlayerSetup(false);
            }
        });
        this.btnLoad.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                view.loadSavedGame();
            }
        });
        this.btnTutorial.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                view.startPlayerSetup(true);
            }
        });
    }

}
