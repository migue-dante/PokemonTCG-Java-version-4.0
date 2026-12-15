package com.pokemonJavaTCG.view;

import com.pokemonJavaTCG.controller.GameController;
import com.pokemonJavaTCG.model.battlesystem.Game;
import com.pokemonJavaTCG.model.cards.Attack;
import com.pokemonJavaTCG.model.cards.PokemonCard;
import com.pokemonJavaTCG.view.audio.AudioManager;
import com.pokemonJavaTCG.view.audio.BackgroundMusic;
import com.pokemonJavaTCG.view.dialogs.BattleDialogs;
import com.pokemonJavaTCG.view.dialogs.TutorialDialogs;
import com.pokemonJavaTCG.view.panels.CoinFlipPanel;
import com.pokemonJavaTCG.view.panels.CreatePlayers;
import com.pokemonJavaTCG.view.panels.GameWindows;
import java.awt.CardLayout;
import java.awt.Component;
import java.util.List;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

public class GuiView implements GameView {

    private GameController controller;
    private PrincipalWindows principalWindows;
    private CoinFlipPanel coinPanel;
    private GameWindows board;
    private boolean tutorial;

    private String playerOneName;
    private String playerOneDeck;
    private String playerTwoName;
    private String playerTwoDeck;

    @Override
    public void start(GameController controller) {
        this.controller = controller;
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                principalWindows = new PrincipalWindows(GuiView.this);
                principalWindows.setLocationRelativeTo(null);
                principalWindows.setVisible(true);
            }
        });
    }

    public void startPlayerSetup(boolean tutorial) {
        this.tutorial = tutorial;
        JPanel container = principalWindows.getContentPanel();
        if (tutorial) {
            new TutorialDialogs(principalWindows).show(
                    "Bienvenidos al tutorial para dos jugadores. Practicarán una partida completa en el mismo equipo.\n"
                    + "Gana quien consiga 3 puntos, deje al rival sin Pokémon o haga que no pueda robar.\n"
                    + "Elijan sus nombres y mazos; recibirán explicaciones durante la partida.");
        }
        container.add(new CreatePlayers(container, 1, this), "PLAYER1");
        ((CardLayout) container.getLayout()).show(container, "PLAYER1");
    }

    // Lanzar moneda
    public void startMatch(CoinFlipPanel coinPanel, String playerOneName, String playerOneDeck,
            String playerTwoName, String playerTwoDeck) {
        this.coinPanel = coinPanel;
        this.playerOneName = playerOneName;
        this.playerOneDeck = playerOneDeck;
        this.playerTwoName = playerTwoName;
        this.playerTwoDeck = playerTwoDeck;
        if (!controller.startMatch(playerOneName, playerOneDeck, playerTwoName, playerTwoDeck)) {
            showPlayerSetup();
        }
    }

    // Boton cargar partida
    public void loadSavedGame() {
        controller.loadGame();
    }

    // Abrir tablero
    public void openBoard() {
        JPanel container = principalWindows.getContentPanel();
        board = new GameWindows(controller, playerOneName, playerOneDeck, playerTwoName, playerTwoDeck, tutorial);
        container.add(board, "GAME_BOARD");
        ((CardLayout) container.getLayout()).show(container, "GAME_BOARD");
        controller.setupField();
    }

    private void startNewMatch() {
        principalWindows.getContentPanel().remove(board);
        board = null;
        showPlayerSetup();
        BackgroundMusic.playIntro();
    }

    // Volver a elegir jugadores
    private void showPlayerSetup() {
        JPanel container = principalWindows.getContentPanel();
        for (Component component : container.getComponents()) {
            if (component instanceof CreatePlayers || component instanceof CoinFlipPanel) {
                container.remove(component);
            }
        }
        container.add(new CreatePlayers(container, 1, this), "PLAYER1");
        ((CardLayout) container.getLayout()).show(container, "PLAYER1");
        container.revalidate();
        container.repaint();
    }

    private BattleDialogs dialogs() {
        Component parent = board;
        if (parent == null) {
            parent = principalWindows;
        }
        return new BattleDialogs(parent);
    }

    @Override
    public void showState(Game game) {
        if (board != null) {
            board.refresh(game);
        }
    }

    @Override
    public void showMessage(String message) {
        if (board != null) {
            board.addLog(message);
        }
        dialogs().showMessage(message);
    }

    @Override
    public void showEvent(String message) {
        if (board != null) {
            board.addLog(message);
        }
    }

    @Override
    public void showError(String message) {
        dialogs().showWarning(message);
    }

    @Override
    public PokemonCard choosePokemon(String message, List<PokemonCard> options, boolean canCancel) {
        return dialogs().choosePokemon(message, options, canCancel);
    }

    @Override
    public Attack chooseAttack(PokemonCard attacker) {
        Attack attack = dialogs().chooseAttack(attacker);
        if (attack != null) {
            AudioManager.getInstance().playEffect(attacker.getAudioPath());
        }
        return attack;
    }

    @Override
    public String chooseSavedGame(List<String> savedGames) {
        return dialogs().chooseSavedGame(savedGames);
    }

    @Override
    public String askSaveGameName(String defaultName) {
        return dialogs().askSaveGameName(defaultName);
    }

    @Override
    public boolean confirmOverwriteSave(String fileName) {
        return dialogs().confirmOverwriteSave(fileName);
    }

    @Override
    public void showCoinResult(String starterName) {
        if (tutorial) {
            new TutorialDialogs(principalWindows).show(
                    "La moneda decide quién empieza. El primer jugador no puede atacar en su primer turno.");
        }
        coinPanel.showResult(starterName);
    }

    @Override
    public void showPreparation(String playerName) {
        if (tutorial) {
            new TutorialDialogs(board).show(playerName + ": elige un Pokémon básico activo y, si quieres, "
                    + "hasta dos básicos en la banca. Las evoluciones no pueden colocarse directamente.");
        }
        dialogs().showPreparation(playerName);
    }

    @Override
    public void showTurnChange(String playerName) {
        board.showTurnTransition(playerName);
    }

    @Override
    public void showLoadedGame(Game game) {
        tutorial = false;
        playerOneName = game.getPlayerOne().getName();
        playerOneDeck = game.getPlayerOne().getDeckType();
        playerTwoName = game.getPlayerTwo().getName();
        playerTwoDeck = game.getPlayerTwo().getDeckType();
        JPanel container = principalWindows.getContentPanel();
        if (board != null) {
            container.remove(board);
        }
        board = new GameWindows(controller, playerOneName, playerOneDeck, playerTwoName, playerTwoDeck, false);
        container.add(board, "GAME_BOARD");
        ((CardLayout) container.getLayout()).show(container, "GAME_BOARD");
    }

    @Override
    public void announceWinner(String winnerName, String reason) {
        if (tutorial) {
            new TutorialDialogs(board).show("Fin del tutorial: " + reason
                    + "\nTambién se puede ganar con 3 puntos de premio o cuando el rival no tiene Pokémon "
                    + "en juego o no puede robar al inicio de su turno.");
        }
        int choice = board.finishGame(winnerName, reason);
        if (choice == 0) {
            startNewMatch();
        } else if (choice == 1) {
            System.exit(0);
        }
    }
}
