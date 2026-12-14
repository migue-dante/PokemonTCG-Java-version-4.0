package com.pokemonJavaTCG.view.panels;

import com.pokemonJavaTCG.controller.GameController;
import com.pokemonJavaTCG.util.ResourceManager;
import com.pokemonJavaTCG.view.Rescalable;
import com.pokemonJavaTCG.view.BattleBackgroundManager;
import com.pokemonJavaTCG.view.ScaleManager;
import com.pokemonJavaTCG.view.ThemeManager;
import com.pokemonJavaTCG.view.audio.BackgroundMusic;
import com.pokemonJavaTCG.view.audio.AudioManager;
import com.pokemonJavaTCG.view.components.HandPanel;
import com.pokemonJavaTCG.view.components.PlayerFieldPanel;
import com.pokemonJavaTCG.view.components.PokemonSlotPanel;
import com.pokemonJavaTCG.view.components.RoundedPanel;
import com.pokemonJavaTCG.view.data.VisualCardData;
import com.pokemonJavaTCG.view.data.VisualPokemonData;
import com.pokemonJavaTCG.view.dialogs.BattleDialogs;
import com.pokemonJavaTCG.view.dialogs.TutorialDialogs;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Image;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.beans.PropertyChangeListener;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;
import com.pokemonJavaTCG.model.battlesystem.Game;
import com.pokemonJavaTCG.model.battlesystem.Hand;
import com.pokemonJavaTCG.model.battlesystem.Player;
import com.pokemonJavaTCG.model.cards.AbstractCard;
import com.pokemonJavaTCG.model.cards.PokemonCard;

public class GameWindows extends JPanel implements Rescalable {

    private final BattleDialogs dialogs = new BattleDialogs(this);
    // Rutas y colores
    private static final String LOGO3_PATH = "/images/windowsAccessories/logo3.png";
    private static final String ENERGY_BASE_PATH = "/images/typesPokemons/typesEnergy/";

    private static final Color BLUE_COLOR = new Color(14, 76, 117);
    private static final Color CARD_COLOR = new Color(208, 214, 222, 235);
    private static final Color SELECTION_BORDER_COLOR = new Color(255, 204, 0);

    // Modos de acción
    private static final String MODE_NONE = "NONE";
    private static final String MODE_ENERGY = "ENERGY";
    private static final String MODE_EVOLVE = "EVOLVE";
    private static final String MODE_PLACE_BENCH = "PLACE_BENCH";

    // Componentes visuales
    private Image backgroundImage;
    private final PropertyChangeListener backgroundListener = event -> loadBackground();
    private JPanel topRedBar;
    private JPanel bottomRedBar;
    private JLabel turnLabel;
    private JTextArea eventLogArea;

    private PlayerFieldPanel playerOneField;
    private PlayerFieldPanel playerTwoField;

    private HandPanel handCardsPanel;
    private JButton energyButton;
    private JButton evolveButton;
    private JButton attackButton;
    private JButton retreatButton;
    private JButton endTurnButton;
    private JButton saveButton;
    private JLabel fieldEnergyIconLabel;

    // Estado de la partida
    private String playerOneName;
    private String playerOneDeck;
    private String playerTwoName;
    private String playerTwoDeck;
    private boolean gameFinished;
    private int currentPlayer = 1;
    private boolean fieldEnergyAvailable = true;
    private String currentFieldEnergy = "Fire";

    private List<VisualCardData> playerOneHand = new ArrayList<>();
    private List<VisualCardData> playerTwoHand = new ArrayList<>();
    private int pendingBenchSlot = -1;

    private String currentMode = MODE_NONE;
    private int selectedCardIndex = -1;
    private JLabel selectedCardLabel = null;
    private PokemonCard selectedBenchPokemon = null;

    // Solo se lee el modelo
    private final GameController controller;
    private final boolean tutorial;
    private final TutorialDialogs tutorialDialogs = new TutorialDialogs(this);
    private Game game;

    public GameWindows(GameController controller, String playerOneName, String playerOneDeck,
            String playerTwoName, String playerTwoDeck, boolean tutorial) {
        this.controller = controller;
        this.tutorial = tutorial;
        this.playerOneName = playerOneName;
        this.playerOneDeck = playerOneDeck;
        this.playerTwoName = playerTwoName;
        this.playerTwoDeck = playerTwoDeck;
        this.currentFieldEnergy = mapDeckToEnergy(playerOneDeck);

        loadBackground();
        initComponents();
        BackgroundMusic.playBattle();
    }

    // =========================================================
    // ACTUALIZACIÓN DESDE EL CONTROLADOR
    // =========================================================

    public void refresh(Game game) {
        this.game = game;
        if (game == null || game.getCurrentPlayer() == null) {
            return;
        }
        // tipo real del mazo
        playerOneDeck = game.getPlayerOne().getDeckType();
        playerTwoDeck = game.getPlayerTwo().getDeckType();
        loadPlayerField(1, game.getPlayerOne(), playerOneDeck, playerOneField);
        loadPlayerField(2, game.getPlayerTwo(), playerTwoDeck, playerTwoField);
        pendingBenchSlot = -1;

        if (game.getCurrentPlayer() == game.getPlayerOne()) {
            currentPlayer = 1;
        } else {
            currentPlayer = 2;
        }
        currentFieldEnergy = mapDeckToEnergy(getCurrentPlayerDeck());
        fieldEnergyAvailable = game.getCurrentPlayer().getAvailableEnergy() > 0;
        clearSelection();
        updateTurnVisualState();
    }

    private void loadPlayerField(int playerNumber, Player player, String deckName, PlayerFieldPanel field) {
        String energyType = mapDeckToEnergy(deckName);
        int selectedSlot = -1;
        if (player == game.getCurrentPlayer()) {
            selectedSlot = pendingBenchSlot;
        }
        field.syncBench(player.getBank(), selectedSlot);
        field.setPokemon(0, toVisualPokemon(player.getActivePokemon(), energyType, player.getActiveRetreatCost()));
        for (int i = 0; i < 2; i++) {
            PokemonCard pokemon = field.getBenchPokemon(i);
            if (pokemon == null) {
                field.setPokemon(i + 1, null);
            } else {
                field.setPokemon(i + 1, toVisualPokemon(pokemon, energyType, pokemon.getRetreatCost()));
            }
        }
        setPlayerHand(playerNumber, toVisualHand(player.getHand()));
        field.setScore(player.getPrizePoints(), player.getDeck().size());
    }

    private VisualPokemonData toVisualPokemon(PokemonCard pokemon, String energyType, int retreatCost) {
        if (pokemon == null) {
            return null;
        }
        return new VisualPokemonData(pokemon.getName(), pokemon.getImagePath(),
                pokemon.getAudioPath(), pokemon.getHealthPoints(), pokemon.getMaxHealthPoints(),
                energyType, getEnergyDisplayName(energyType), pokemon.getAttachedEnergy(), retreatCost,
                pokemon.getStageName());
    }

    private List<VisualCardData> toVisualHand(Hand hand) {
        List<VisualCardData> visualHand = new ArrayList<>();
        for (AbstractCard card : hand.getCards()) {
            visualHand.add(new VisualCardData(card.getName(), buildSpritePath(card)));
        }
        return visualHand;
    }

    private String buildSpritePath(AbstractCard card) {
        if (card instanceof PokemonCard) {
            return ((PokemonCard) card).getImagePath();
        }
        String name = card.getName();
        if (name.equals("Pocion") || name.equals("Poción")) {
            return "/images/objects/potion.png";
        }
        if (name.equals("Poke Ball")) {
            return "/images/objects/pokeball.png";
        }
        if (name.equals("Turbo Velocidad")) {
            return "/images/objects/x-speed.png";
        }
        if (name.equals("Investigacion del Profesor")) {
            return "/images/trainers/oak.png";
        }
        if (name.equals("Misty")) {
            return "/images/trainers/misty.png";
        }
        return null;
    }

    // =========================================================
    // CONSTRUCCIÓN DE INTERFAZ
    // =========================================================

    private void loadBackground() {
        backgroundImage = BattleBackgroundManager.getInstance().getImage();
        repaint();
    }

    @Override
    public void addNotify() {
        super.addNotify();
        BattleBackgroundManager.getInstance().addChangeListener(backgroundListener);
        loadBackground();
    }

    @Override
    public void removeNotify() {
        BattleBackgroundManager.getInstance().removeChangeListener(backgroundListener);
        super.removeNotify();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (backgroundImage != null && topRedBar != null && bottomRedBar != null) {
            int top = topRedBar.getHeight();
            g.drawImage(backgroundImage, 0, top, getWidth(), bottomRedBar.getY() - top, this);
        }
    }

    private void initComponents() {
        setLayout(null);
        setPreferredSize(new Dimension(800, 500));

        // Barras superior e inferior
        topRedBar = new JPanel();
        ThemeManager.getInstance().registerBarPanel(topRedBar);
        topRedBar.setBounds(0, 0, 800, 26);
        add(topRedBar);

        bottomRedBar = new JPanel();
        ThemeManager.getInstance().registerBarPanel(bottomRedBar);
        bottomRedBar.setLayout(null);
        bottomRedBar.setBounds(0, 444, 800, 56);
        add(bottomRedBar);

        JLabel logoLabel = new JLabel();
        ImageIcon logoIcon = ResourceManager.loadIcon(LOGO3_PATH, 215, 50);
        if (logoIcon != null) {
            logoLabel.setIcon(logoIcon);
        }
        logoLabel.setBounds(10, 3, 215, 50);
        bottomRedBar.add(logoLabel);

        // Energía del campo
        RoundedPanel fieldEnergyPanel = new RoundedPanel(20, CARD_COLOR);
        fieldEnergyPanel.setLayout(null);
        fieldEnergyPanel.setBounds(455, 8, 195, 40);
        bottomRedBar.add(fieldEnergyPanel);

        JLabel fieldEnergyTextLabel = new JLabel("Energía del campo", SwingConstants.CENTER);
        fieldEnergyTextLabel.setFont(new Font("SansSerif", Font.BOLD, 12));
        fieldEnergyTextLabel.setBounds(8, 10, 120, 20);
        fieldEnergyPanel.add(fieldEnergyTextLabel);

        fieldEnergyIconLabel = new JLabel("", SwingConstants.CENTER);
        fieldEnergyIconLabel.putClientProperty(ScaleManager.DYNAMIC_ICON_KEY, Boolean.TRUE);
        fieldEnergyIconLabel.setFont(new Font("SansSerif", Font.BOLD, 11));
        fieldEnergyIconLabel.setBounds(130, 8, 56, 24);
        fieldEnergyPanel.add(fieldEnergyIconLabel);

        endTurnButton = createBlueButton("Pasar turno", 15);
        endTurnButton.setBounds(660, 6, 130, 44);
        bottomRedBar.add(endTurnButton);

        saveButton = createBlueButton("Guardar partida", 13);
        saveButton.setBounds(300, 10, 140, 36);
        bottomRedBar.add(saveButton);

        // Marcadores y turno
        RoundedPanel turnPanel = new RoundedPanel(20, BLUE_COLOR);
        turnPanel.setLayout(null);
        turnPanel.setBounds(305, 34, 190, 30);
        add(turnPanel);

        turnLabel = new JLabel("", SwingConstants.CENTER);
        turnLabel.setForeground(Color.WHITE);
        turnLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        turnLabel.setBounds(5, 3, 180, 24);
        turnPanel.add(turnLabel);

        PlayerFieldPanel.SlotClickListener slotListener = new PlayerFieldPanel.SlotClickListener() {
            @Override
            public void slotClicked(PokemonSlotPanel slot) {
                handleFieldSlotClick(slot);
            }
        };
        playerTwoField = new PlayerFieldPanel(2, playerTwoName, slotListener);
        playerTwoField.setBounds(0, 32, 356, 241);
        add(playerTwoField);
        playerOneField = new PlayerFieldPanel(1, playerOneName, slotListener);
        playerOneField.setBounds(444, 32, 356, 241);
        add(playerOneField);

        // Registro de eventos
        RoundedPanel eventLogPanel = new RoundedPanel(20, CARD_COLOR);
        eventLogPanel.setLayout(null);
        eventLogPanel.setBounds(188, 252, 424, 100);
        add(eventLogPanel);

        eventLogArea = new JTextArea();
        eventLogArea.setEditable(false);
        eventLogArea.setLineWrap(true);
        eventLogArea.setWrapStyleWord(true);
        eventLogArea.setFont(new Font("SansSerif", Font.PLAIN, 11));
        eventLogArea.setOpaque(false);

        JScrollPane eventLogScroll = new JScrollPane(eventLogArea);
        eventLogScroll.setOpaque(false);
        eventLogScroll.getViewport().setOpaque(false);
        eventLogScroll.setBorder(null);
        eventLogScroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        eventLogScroll.setBounds(10, 6, 406, 88);
        eventLogPanel.add(eventLogScroll);

        // Mano desplazable
        addFieldLabel("Mano", 15, 336, 75);

        RoundedPanel handContainerPanel = new RoundedPanel(25, CARD_COLOR);
        handContainerPanel.setLayout(null);
        handContainerPanel.setBounds(15, 360, 590, 76);
        add(handContainerPanel);

        handCardsPanel = new HandPanel(new HandPanel.CardClickListener() {
            @Override
            public void cardClicked(int index, JLabel label) {
                handleHandCardClick(index, label);
            }
        });

        JScrollPane handScrollPane = new JScrollPane(handCardsPanel);
        handScrollPane.setOpaque(false);
        handScrollPane.getViewport().setOpaque(false);
        handScrollPane.setBorder(null);
        handScrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_NEVER);
        handScrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        handScrollPane.setBounds(10, 4, 570, 68);
        handContainerPanel.add(handScrollPane);

        // Botones de acción
        energyButton = createBlueButton("Energía", 12);
        energyButton.setBounds(615, 360, 84, 35);
        add(energyButton);

        evolveButton = createBlueButton("Evolucionar", 12);
        evolveButton.setBounds(704, 360, 86, 35);
        add(evolveButton);

        attackButton = createBlueButton("Atacar", 12);
        attackButton.setBounds(615, 401, 84, 35);
        add(attackButton);

        retreatButton = createBlueButton("Retirada", 12);
        retreatButton.setBounds(704, 401, 86, 35);
        add(retreatButton);

        configureButtonActions();
        updateTurnVisualState();
    }

    private void addFieldLabel(String text, int x, int y, int width) {
        RoundedPanel pill = new RoundedPanel(16, CARD_COLOR);
        pill.setLayout(null);
        pill.setBounds(x, y, width, 20);
        JLabel lbl = new JLabel(text, SwingConstants.CENTER);
        lbl.setFont(new Font("SansSerif", Font.BOLD, 11));
        lbl.setBounds(2, 2, width - 4, 16);
        pill.add(lbl);
        add(pill);
    }

    private JButton createBlueButton(String text, int fontSize) {
        JButton btn = new JButton(text);
        btn.setBackground(BLUE_COLOR);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("SansSerif", Font.BOLD, fontSize));
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createLineBorder(Color.BLACK, 1));
        return btn;
    }

    // =========================================================
    // EVENTOS DE BOTONES: TODO VA AL CONTROLADOR
    // =========================================================

    private void configureButtonActions() {
        energyButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (game == null || gameFinished) return;
                showTutorial("Puedes adjuntar una energía de la zona a uno de tus Pokémon por turno. "
                        + "Pulsa Energía y selecciona tu Pokémon activo o uno de la banca.");
                toggleActionMode(MODE_ENERGY, energyButton);
            }
        });

        evolveButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (game == null || gameFinished) return;
                showTutorial("Elige un Pokémon propio y evoluciona con una carta compatible de tu mano. "
                        + "No se puede evolucionar en el primer turno, ni el turno en que entra o evoluciona.");
                toggleActionMode(MODE_EVOLVE, evolveButton);
                if (currentMode.equals(MODE_EVOLVE) && !tutorial) {
                    dialogs.showEvolutionInstructions();
                }
            }
        });

        retreatButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (game == null || gameFinished) return;
                showTutorial("Elige un Pokémon de la banca para reemplazar al activo. Debes descartar "
                        + "tantas energías del activo como indique su costo de retirada. El Pokémon retirado "
                        + "vuelve a tu mano con sus PS y energías restantes.");
                clearSelection();
                controller.retreat();
            }
        });

        attackButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (game == null || gameFinished) return;
                showTutorial("Elige un ataque para dañar al Pokémon activo rival. Necesitas la energía indicada; "
                        + "solo puedes atacar una vez por turno y quien inicia no ataca en su primer turno.");
                clearSelection();
                controller.attack();
            }
        });

        saveButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (game == null || gameFinished) return;
                clearSelection();
                controller.saveGame();
            }
        });

        endTurnButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (game == null || gameFinished) return;
                showTutorial("Termina tu turno y pasa el equipo al otro jugador. La energía de la zona no usada "
                        + "se pierde y los efectos que duran este turno terminan.");
                clearSelection();
                controller.endTurn();
            }
        });
    }

    // =========================================================
    // INTERACCIÓN CON TABLERO Y MANO
    // =========================================================

    private void handleFieldSlotClick(PokemonSlotPanel slot) {
        if (game == null || gameFinished) {
            return;
        }
        PokemonCard pokemon = getPokemonInSlot(slot);

        if (currentMode.equals(MODE_PLACE_BENCH)) {
            handlePlaceBenchClick(slot, pokemon);
            return;
        }
        if (currentMode.equals(MODE_ENERGY)) {
            clearSelection();
            controller.attachEnergy(pokemon);
            return;
        }
        if (currentMode.equals(MODE_EVOLVE)) {
            clearSelection();
            if (controller.evolve(pokemon)) {
                PokemonCard evolution = getPokemonInSlot(slot);
                AudioManager.getInstance().playEffect(evolution.getAudioPath());
                dialogs.showEvolution(pokemon.getName(), evolution.getName());
            }
            return;
        }

        if (slot.getData() != null) {
            AudioManager.getInstance().playEffect(slot.getData().getAudioPath());
        }
    }

    private void handlePlaceBenchClick(PokemonSlotPanel slot, PokemonCard occupyingPokemon) {
        if (slot.getOwner() != currentPlayer) {
            showWarning("No puedes colocar Pokémon en el campo rival.");
            return;
        }
        if (slot.getSlotType() == 0) {
            showWarning("Selecciona uno de los dos espacios de la banca.");
            return;
        }
        if (occupyingPokemon != null) {
            showWarning("Ese espacio de la banca ya está ocupado.");
            return;
        }

        PokemonCard pokemon = selectedBenchPokemon;
        clearSelection();
        pendingBenchSlot = slot.getSlotType() - 1;
        if (controller.placeOnBench(pokemon)) {
            AudioManager.getInstance().playEffect(pokemon.getAudioPath());
        }
        pendingBenchSlot = -1;
    }

    private void handleHandCardClick(int index, JLabel cardLabel) {
        if (game == null || gameFinished) {
            return;
        }
        AbstractCard card = game.getCurrentPlayer().getHand().getCard(index);
        if (card == null) {
            return;
        }

        // Selección de Pokémon básico para banca
        if (card instanceof PokemonCard) {
            PokemonCard pokemon = (PokemonCard) card;
            if (!pokemon.isBasicPokemon()) {
                showTutorial("Las evoluciones se juegan con el botón Evolucionar, no directamente desde la mano.");
                clearSelection();
                showWarning("Para usar " + pokemon.getName() + ", toca el botón Evolucionar y luego el Pokémon que quieres evolucionar.");
                return;
            }
            if (currentMode.equals(MODE_PLACE_BENCH) && selectedCardIndex == index) {
                clearSelection();
                return;
            }

            showTutorial("Un Pokémon básico puede entrar en una casilla libre de tu banca.");
            clearSelection();
            if (!dialogs.confirmBenchSelection(pokemon.getName())) {
                return;
            }

            currentMode = MODE_PLACE_BENCH;
            selectedCardIndex = index;
            selectedBenchPokemon = pokemon;
            selectedCardLabel = cardLabel;
            cardLabel.setBorder(BorderFactory.createLineBorder(SELECTION_BORDER_COLOR, 3));
            return;
        }

        // Cartas de entrenador u objeto
        clearSelection();
        if (tutorial) {
            tutorialDialogs.showCard(card);
        }
        if (dialogs.confirmCard(card.getName())) {
            controller.playCard(card);
        }
    }

    // =========================================================
    // ESTADO VISUAL Y CONSULTAS AUXILIARES
    // =========================================================

    private void toggleActionMode(String newMode, JButton targetButton) {
        if (currentMode.equals(newMode)) {
            clearSelection();
        } else {
            clearSelection();
            currentMode = newMode;
            targetButton.setBorder(BorderFactory.createLineBorder(SELECTION_BORDER_COLOR, 3));
        }
    }

    private void clearSelection() {
        currentMode = MODE_NONE;
        selectedCardIndex = -1;
        selectedBenchPokemon = null;
        if (selectedCardLabel != null) {
            selectedCardLabel.setBorder(null);
            selectedCardLabel = null;
        }
        energyButton.setBorder(BorderFactory.createLineBorder(Color.BLACK, 1));
        evolveButton.setBorder(BorderFactory.createLineBorder(Color.BLACK, 1));
        retreatButton.setBorder(BorderFactory.createLineBorder(Color.BLACK, 1));
    }

    private void updateTurnVisualState() {
        if (game != null && game.getTurnNumber() > 0) {
            turnLabel.setText("Turno " + game.getTurnNumber() + ": " + getCurrentPlayerName());
        } else {
            turnLabel.setText("Turno: " + getCurrentPlayerName());
        }
        updateFieldEnergyIcon();
        handCardsPanel.setCards(getCurrentHand());
    }

    private void updateFieldEnergyIcon() {
        if (!fieldEnergyAvailable) {
            fieldEnergyIconLabel.setIcon(null);
            fieldEnergyIconLabel.setText("Usada");
            return;
        }
        fieldEnergyIconLabel.setText("");
        ScaleManager scale = ScaleManager.getInstance();
        ImageIcon icon = ResourceManager.loadIcon(ENERGY_BASE_PATH + currentFieldEnergy + ".png",
                scale.scaleMin(52), scale.scaleMin(22));
        if (icon != null) {
            fieldEnergyIconLabel.setIcon(icon);
        } else {
            fieldEnergyIconLabel.setText(getEnergyDisplayName(currentFieldEnergy).toUpperCase());
        }
    }

    // Pantalla de cambio
    public void showTurnTransition(String nextPlayerName) {
        handCardsPanel.clearCards();
        turnLabel.setText("Cambio de turno");

        String[] options = {"Continuar"};
        JOptionPane.showOptionDialog(this,
                "Turno de " + nextPlayerName + ".\nPásale el computador y presiona Continuar.",
                "Cambio de turno", JOptionPane.DEFAULT_OPTION, JOptionPane.INFORMATION_MESSAGE,
                null, options, options[0]);
    }

    // Devuelve la opción elegida
    public int finishGame(String winnerName, String reason) {
        gameFinished = true;
        clearSelection();
        energyButton.setEnabled(false);
        evolveButton.setEnabled(false);
        retreatButton.setEnabled(false);
        attackButton.setEnabled(false);
        endTurnButton.setEnabled(false);
        saveButton.setEnabled(false);
        BackgroundMusic.stop();

        addLog("Fin de la partida. " + reason);
        String message = "¡" + winnerName + " es el nuevo Campeón Pokémon!\n" + reason
                + "\n\n¿Qué quieres hacer?";
        String[] options = {"Nueva partida", "Salir"};
        return JOptionPane.showOptionDialog(this, message, "Partida terminada",
                JOptionPane.DEFAULT_OPTION, JOptionPane.INFORMATION_MESSAGE, null, options, options[0]);
    }

    public void addLog(String message) {
        eventLogArea.append(message.replace("\n", " ") + "\n");
        eventLogArea.setCaretPosition(eventLogArea.getDocument().getLength());
    }

    @Override
    public void onScaleChanged() {
        updateFieldEnergyIcon();
    }

    private PokemonCard getPokemonInSlot(PokemonSlotPanel slot) {
        Player owner;
        PlayerFieldPanel field;
        if (slot.getOwner() == 1) {
            owner = game.getPlayerOne();
            field = playerOneField;
        } else {
            owner = game.getPlayerTwo();
            field = playerTwoField;
        }
        if (slot.getSlotType() == 0) {
            return owner.getActivePokemon();
        }
        return field.getBenchPokemon(slot.getSlotType() - 1);
    }

    private List<VisualCardData> getCurrentHand() {
        if (currentPlayer == 1) {
            return playerOneHand;
        }
        return playerTwoHand;
    }

    private String getCurrentPlayerName() {
        if (currentPlayer == 1) {
            return playerOneName;
        }
        return playerTwoName;
    }

    private String getCurrentPlayerDeck() {
        if (currentPlayer == 1) {
            return playerOneDeck;
        }
        return playerTwoDeck;
    }

    private String mapDeckToEnergy(String deck) {
        if (deck == null) return "Normal";
        String deckName = deck.toLowerCase();
        if (deckName.contains("fuego")) return "Fire";
        if (deckName.contains("agua")) return "Water";
        if (deckName.contains("el")) return "Electric";
        if (deckName.contains("ps")) return "Psychic";
        return "Normal";
    }

    private String getEnergyDisplayName(String energyType) {
        if (energyType == null) return "";
        if (energyType.equalsIgnoreCase("Fire")) return "Fuego";
        if (energyType.equalsIgnoreCase("Water")) return "Agua";
        if (energyType.equalsIgnoreCase("Electric")) return "Eléctrica";
        if (energyType.equalsIgnoreCase("Psychic")) return "Psíquica";
        return energyType;
    }

    private void showWarning(String message) {
        dialogs.showWarning(message);
    }

    private void showTutorial(String message) {
        if (tutorial) {
            tutorialDialogs.show(message);
        }
    }

    // =========================================================
    // CONTRATO PÚBLICO Y DTOs
    // =========================================================

    private void setPlayerHand(int playerNumber, List<VisualCardData> cards) {
        if (playerNumber == 1) {
            this.playerOneHand = cards;
        } else {
            this.playerTwoHand = cards;
        }
        if (this.currentPlayer == playerNumber) {
            handCardsPanel.setCards(getCurrentHand());
        }
    }

}