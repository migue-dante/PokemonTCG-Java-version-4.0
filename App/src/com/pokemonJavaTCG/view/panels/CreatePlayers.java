package com.pokemonJavaTCG.view.panels;

import com.pokemonJavaTCG.controller.GameController;
import com.pokemonJavaTCG.util.ResourceManager;
import com.pokemonJavaTCG.util.ValidationUtil;
import com.pokemonJavaTCG.view.GuiView;
import com.pokemonJavaTCG.view.ThemeManager;
import com.pokemonJavaTCG.view.dialogs.PlayerDialogs;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.LayoutManager;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.border.Border;

public class CreatePlayers extends JPanel {
    private static final String NAME_PLACEHOLDER = "Escribe tu nombre |";
    private JPanel redPaneltop;
    private JPanel redPanelbottom;
    private JPanel bluePanelVerticalRight;
    private JLabel lblJugador;
    private JTextField txtNombre;
    private JComboBox<String> cmbDeck;
    private JButton btnSiguiente;
    private JLabel pokeballsVerticales;
    private JLabel logoSmall;
    private int numeroJugador;
    private String nombreP1;
    private String deckP1;
    private JPanel containerRef;
    private GuiView view;

    public CreatePlayers(JPanel container, int numeroJugador, GuiView view) {
        this.containerRef = container;
        this.numeroJugador = numeroJugador;
        this.view = view;
        this.initComponents();
    }

    public CreatePlayers(JPanel container, int numeroJugador, GuiView view, String nombreP1, String deckP1) {
        this.containerRef = container;
        this.numeroJugador = numeroJugador;
        this.view = view;
        this.nombreP1 = nombreP1;
        this.deckP1 = deckP1;
        this.initComponents();
    }

    private void initComponents() {
        this.setBackground(Color.WHITE);
        this.setLayout((LayoutManager)null);
        this.bluePanelVerticalRight = new JPanel();
        this.bluePanelVerticalRight.setBackground(new Color(14, 76, 117));
        this.bluePanelVerticalRight.setBounds(700, 0, 100, 500);
        this.add(this.bluePanelVerticalRight);
        this.redPaneltop = new JPanel();
        ThemeManager.getInstance().registerBarPanel(this.redPaneltop);
        this.redPaneltop.setBounds(0, 0, 700, 110);
        this.add(this.redPaneltop);
        this.redPanelbottom = new JPanel();
        ThemeManager.getInstance().registerBarPanel(this.redPanelbottom);
        this.redPanelbottom.setLayout(null);
        this.redPanelbottom.setBounds(0, 390, 700, 110);
        this.add(this.redPanelbottom);
        String[] opcionesDeck = new String[]{"Escoje tu Deck...", "Fuego", "Agua", "Eléctrico", "Psíquico",
                GameController.SAVED_DECK};
        this.cmbDeck = new JComboBox<>(opcionesDeck);
        this.cmbDeck.setFont(new Font("SansSerif", 1, 18));
        this.cmbDeck.setBackground(Color.WHITE);
        this.lblJugador = new JLabel("Jugador " + this.numeroJugador, 0);
        this.lblJugador.setOpaque(true);
        this.lblJugador.setBackground(new Color(14, 76, 117));
        this.lblJugador.setForeground(Color.WHITE);
        this.lblJugador.setFont(new Font("SansSerif", 1, 18));
        this.txtNombre = new JTextField(NAME_PLACEHOLDER);
        this.txtNombre.setFont(new Font("SansSerif", 1, 22));
        this.txtNombre.setBorder((Border)null);
        this.txtNombre.addFocusListener(new FocusAdapter() {
            public void focusGained(FocusEvent e) {
                if (CreatePlayers.this.txtNombre.getText().equals(NAME_PLACEHOLDER)) {
                    CreatePlayers.this.txtNombre.setText("");
                }

            }

            public void focusLost(FocusEvent e) {
                if (CreatePlayers.this.txtNombre.getText().isEmpty()) {
                    CreatePlayers.this.txtNombre.setText(NAME_PLACEHOLDER);
                }

            }
        });
        if (this.numeroJugador == 1) {
            this.lblJugador.setBounds(50, 160, 130, 40);
            this.txtNombre.setBounds(50, 210, 300, 40);
            this.cmbDeck.setBounds(450, 210, 210, 40);
        } else {
            this.cmbDeck.setBounds(80, 210, 210, 40);
            this.lblJugador.setBounds(450, 160, 130, 40);
            this.txtNombre.setBounds(450, 210, 220, 40);
        }

        this.add(this.lblJugador);
        this.setComponentZOrder(this.lblJugador, 0);
        this.add(this.txtNombre);
        this.setComponentZOrder(this.txtNombre, 0);
        this.add(this.cmbDeck);
        this.setComponentZOrder(this.cmbDeck, 0);
        this.btnSiguiente = new JButton("Siguiente");
        this.btnSiguiente.setBackground(new Color(14, 76, 117));
        this.btnSiguiente.setForeground(Color.WHITE);
        this.btnSiguiente.setFont(new Font("SansSerif", 1, 18));
        this.btnSiguiente.setFocusPainted(false);
        this.btnSiguiente.setBounds(530, 30, 140, 45);
        this.redPanelbottom.add(this.btnSiguiente);
        this.pokeballsVerticales = new JLabel("", 0);
        ImageIcon iconPokeballs = ResourceManager.loadIcon("/images/windowsAccessories/vertical_pokeballs_recortadas.png", 100, 380);
        if (iconPokeballs != null) {
            this.pokeballsVerticales.setIcon(iconPokeballs);
        }

        this.pokeballsVerticales.setBounds(700, 5, 100, 380);
        this.add(this.pokeballsVerticales);
        this.setComponentZOrder(this.pokeballsVerticales, 0);
        this.logoSmall = new JLabel();
        ImageIcon iconLogo2 = ResourceManager.loadIcon("/images/windowsAccessories/logo2.png", 90, 90);
        if (iconLogo2 != null) {
            this.logoSmall.setIcon(iconLogo2);
        }

        this.logoSmall.setBounds(705, 395, 90, 90);
        this.add(this.logoSmall);
        this.setComponentZOrder(this.logoSmall, 0);
        this.btnSiguiente.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                String nombreActual = CreatePlayers.this.txtNombre.getText().trim();
                String deckActual = (String)CreatePlayers.this.cmbDeck.getSelectedItem();
                if (ValidationUtil.isPlayerNameEntered(nombreActual, NAME_PLACEHOLDER) && CreatePlayers.this.cmbDeck.getSelectedIndex() != 0) {
                    if (ValidationUtil.hasForbiddenChar(nombreActual)) {
                        PlayerDialogs.showForbiddenChar(CreatePlayers.this);
                        return;
                    }
                    if (CreatePlayers.this.numeroJugador == 2 && nombreActual.equalsIgnoreCase(CreatePlayers.this.nombreP1)) {
                        PlayerDialogs.showDuplicatePlayerName(CreatePlayers.this);
                        return;
                    }
                    if (CreatePlayers.this.numeroJugador == 1) {
                        CreatePlayers panelP2 = new CreatePlayers(CreatePlayers.this.containerRef, 2, CreatePlayers.this.view, nombreActual, deckActual);
                        CreatePlayers.this.containerRef.add(panelP2, "PLAYER2");
                        CardLayout cl = (CardLayout)CreatePlayers.this.containerRef.getLayout();
                        cl.show(CreatePlayers.this.containerRef, "PLAYER2");
                    } else {
                        CoinFlipPanel coinPanel = new CoinFlipPanel(
                                CreatePlayers.this.view,
                                CreatePlayers.this.nombreP1,
                                CreatePlayers.this.deckP1,
                                nombreActual,
                                deckActual);
                        CreatePlayers.this.containerRef.add(coinPanel, "COIN_FLIP");
                        CardLayout cl = (CardLayout)CreatePlayers.this.containerRef.getLayout();
                        cl.show(CreatePlayers.this.containerRef, "COIN_FLIP");
                    }

                } else {
                    PlayerDialogs.showMissingPlayerData(CreatePlayers.this);
                }
            }
        });
    }

}
