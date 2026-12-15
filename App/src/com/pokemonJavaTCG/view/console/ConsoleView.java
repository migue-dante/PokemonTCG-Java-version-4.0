package com.pokemonJavaTCG.view.console;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import com.pokemonJavaTCG.controller.GameController;
import com.pokemonJavaTCG.model.battlesystem.Game;
import com.pokemonJavaTCG.model.battlesystem.Player;
import com.pokemonJavaTCG.model.cards.AbstractCard;
import com.pokemonJavaTCG.model.cards.Attack;
import com.pokemonJavaTCG.model.cards.ObjectCard;
import com.pokemonJavaTCG.model.cards.PokemonCard;
import com.pokemonJavaTCG.model.cards.TrainerCard;
import com.pokemonJavaTCG.util.ValidationUtil;
import com.pokemonJavaTCG.view.GameView;

public class ConsoleView implements GameView {

    private final Scanner scanner;
    private GameController controller;
    private Game game;
    private boolean running;
    private boolean matchOver;

    public ConsoleView(Scanner scanner) {
        this.scanner = scanner;
    }

// iniciar partida
    @Override
    public void start(GameController controller) {
        this.controller = controller;
        running = true;
        clearConsole();

        while (running) {
            showMainMenu();
            System.out.println("Selecciona una opcion:");
            int choice = readChoice(0, 2);

            if (!running || choice == 0) {
                running = false;
            } else {
                if (choice == 1) {
                    startQuickMatch();
                } else {
                    loadSavedMatch();
                }
                if (running) {
                    pauseAndClear("Presiona ENTER para volver al menu principal.");
                }
            }
        }
    }

// Menu de inicio
    private void showMainMenu() {
        System.out.println("       POKEMON TCG POCKET Java Version");
        System.out.println("1. Iniciar partida rapida");
        System.out.println("2. Cargar partida guardada");
        System.out.println("0. Salir");
        System.out.println("-----------------------------------");
    }

    private void startQuickMatch() {
        String firstName = "";
        while (running && firstName.isEmpty()) {
            System.out.println("Nombre del jugador 1:");
            if (!scanner.hasNextLine()) {
                running = false;
                return;
            }
            firstName = scanner.nextLine().trim();
            if (!ValidationUtil.hasText(firstName)) {
                System.out.println("El nombre no puede estar vacio.");
            } else if (ValidationUtil.hasForbiddenChar(firstName)) {
                System.out.println("El nombre no puede tener el caracter ;");
                firstName = "";
            }
        }

        String secondName = "";
        while (running && secondName.isEmpty()) {
            System.out.println("Nombre del jugador 2:");
            if (!scanner.hasNextLine()) {
                running = false;
                return;
            }
            secondName = scanner.nextLine().trim();
            if (!ValidationUtil.hasText(secondName)) {
                System.out.println("El nombre no puede estar vacio.");
            } else if (ValidationUtil.hasForbiddenChar(secondName)) {
                System.out.println("El nombre no puede tener el caracter ;");
                secondName = "";
            } else if (secondName.equalsIgnoreCase(firstName)) {
                System.out.println("Ese nombre ya lo usa el jugador 1. Elige otro nombre.");
                secondName = "";
            }
        }

        String firstDeck = chooseThemeDeck(firstName);
        if (!running) {
            return;
        }
        String secondDeck = chooseThemeDeck(secondName);
        if (!running) {
            return;
        }

        // Todo pasa por el controlador
        matchOver = false;
        if (!controller.startMatch(firstName, firstDeck, secondName, secondDeck)) {
            return;
        }
        if (!running) {
            return;
        }
        controller.setupField();
        playMatch();
    }

    // Retomar partida
    private void loadSavedMatch() {
        matchOver = false;
        if (controller.loadGame()) {
            playMatch();
        }
    }

    private String chooseThemeDeck(String playerName) {
        System.out.println("\nElije tu tipo de mazo \n" + playerName);
        System.out.println("1. Mazo de fuego");
        System.out.println("2. Mazo de agua");
        System.out.println("3. Mazo electrico");
        System.out.println("4. Mazo psiquico");
        System.out.println("5. Mi mazo guardado");
        System.out.print("Escoje tu opcion: (1-5)");

        int choice = readChoice(1, 5);
        switch (choice) {
            case 5:
                return GameController.SAVED_DECK;
            case 2:
                return "Agua";
            case 3:
                return "Eléctrico";
            case 4:
                return "Psíquico";
            default:
                return "Fuego";
        }
    }

//gestion de turnos y acciones
    private void playMatch() {
        while (running && !matchOver) {
            showTurnMenu();
            System.out.println("Elige una accion:");
            int action = readChoice(1, 8);
            if (!running) {
                return;
            }
            executeAction(action);
        }
    }

    private void showTurnMenu() {
        System.out.println("\n-----------------------------------");
        System.out.println("Acciones disponibles:");
        System.out.println("1. Adjuntar energia de zona");
        System.out.println("2. Jugar carta de entrenador u objeto");
        System.out.println("3. Colocar Pokemon basico en la banca");
        System.out.println("4. Retirar Pokemon activo");
        System.out.println("5. Atacar");
        System.out.println("6. Evolucionar Pokemon");
        System.out.println("7. Pasar turno");
        System.out.println("8. Guardar partida");
        System.out.println("-----------------------------------");
    }

    private void executeAction(int action) {
        switch (action) {
            case 1:
                attachEnergy();
                break;
            case 2:
                playPlayableCard();
                break;
            case 3:
                placeOnBench();
                break;
            case 4:
                controller.retreat();
                break;
            case 5:
                controller.attack();
                break;
            case 6:
                evolve();
                break;
            case 7:
                controller.endTurn();
                break;
            case 8:
                controller.saveGame();
                break;
            default:
                System.out.println("La opcion de accion no es valida.");
                break;
        }
    }

    private void attachEnergy() {
        PokemonCard pokemon = choosePokemon("Elige el Pokemon que recibe la energia:",
                getPokemonInPlay(game.getCurrentPlayer()), true);
        if (pokemon != null) {
            controller.attachEnergy(pokemon);
        }
    }

    private void playPlayableCard() {
        ArrayList<AbstractCard> playableCards = new ArrayList<>();
        for (AbstractCard card : game.getCurrentPlayer().getHand().getCards()) {
            if (card instanceof TrainerCard || card instanceof ObjectCard) {
                playableCards.add(card);
            }
        }
        if (playableCards.isEmpty()) {
            System.out.println("No tienes cartas de entrenador u objeto en la mano.");
            return;
        }

        System.out.println("\nCartas jugables (objetos sin limite; un soporte por turno):");
        System.out.println("0. Ninguna");
        for (int i = 0; i < playableCards.size(); i++) {
            System.out.println((i + 1) + ". " + playableCards.get(i).getName()
                    + " (" + playableCards.get(i).getCardType() + ")");
        }
        System.out.println("Elige la carta:");
        int choice = readChoice(0, playableCards.size());
        if (running && choice > 0) {
            controller.playCard(playableCards.get(choice - 1));
        }
    }

    private void placeOnBench() {
        ArrayList<PokemonCard> basicPokemon = game.getCurrentPlayer().getHand().getBasicPokemonCards();
        if (basicPokemon.isEmpty()) {
            System.out.println("No tienes Pokemon basicos en la mano.");
            return;
        }
        PokemonCard pokemon = choosePokemon("Elige el Pokemon para la banca:", basicPokemon, true);
        if (pokemon != null) {
            controller.placeOnBench(pokemon);
        }
    }

    private void evolve() {
        PokemonCard pokemon = choosePokemon("Elige el Pokemon que quieres evolucionar:",
                getPokemonInPlay(game.getCurrentPlayer()), true);
        if (pokemon != null) {
            controller.evolve(pokemon);
        }
    }

    private ArrayList<PokemonCard> getPokemonInPlay(Player player) {
        ArrayList<PokemonCard> pokemonInPlay = new ArrayList<>();
        if (player.getActivePokemon() != null) {
            pokemonInPlay.add(player.getActivePokemon());
        }
        pokemonInPlay.addAll(player.getBank());
        return pokemonInPlay;
    }

//metodos que pide el controlador
    @Override
    public void showState(Game game) {
        this.game = game;
        showField();
    }

    @Override
    public void showMessage(String message) {
        System.out.println(message);
    }

    @Override
    public void showEvent(String message) {
        System.out.println(message);
    }

    @Override
    public void showError(String message) {
        System.out.println(message);
    }

    @Override
    public PokemonCard choosePokemon(String message, List<PokemonCard> options, boolean canCancel) {
        if (options.isEmpty()) {
            return null;
        }
        System.out.println("\n" + message);
        if (canCancel) {
            System.out.println("0. Ninguno");
        }
        for (int i = 0; i < options.size(); i++) {
            System.out.println((i + 1) + ". " + options.get(i));
        }

        System.out.println("Seleccion:");
        int minimum = 1;
        if (canCancel) {
            minimum = 0;
        }
        int choice = readChoice(minimum, options.size());
        if (choice == 0) {
            return null;
        }
        return options.get(choice - 1);
    }

    @Override
    public Attack chooseAttack(PokemonCard attacker) {
        ArrayList<Attack> attacks = attacker.getAttacks();
        System.out.println("\nAtaques de " + attacker.getName() + ":");
        System.out.println("0. Cancelar");
        for (int i = 0; i < attacks.size(); i++) {
            System.out.println((i + 1) + ". " + attacks.get(i));
        }
        System.out.println("Elige el ataque:");
        int choice = readChoice(0, attacks.size());
        if (choice == 0) {
            return null;
        }
        return attacks.get(choice - 1);
    }

    @Override
    public String chooseSavedGame(List<String> savedGames) {
        if (savedGames == null || savedGames.isEmpty()) {
            return null;
        }
        System.out.println("\nPartidas guardadas disponibles:");
        for (int i = 0; i < savedGames.size(); i++) {
            System.out.println((i + 1) + ". " + savedGames.get(i));
        }
        System.out.println("0. Cancelar");
        int choice = readChoice(0, savedGames.size());
        if (!running || choice == 0) {
            return null;
        }
        return savedGames.get(choice - 1);
    }

    @Override
    public String askSaveGameName(String defaultName) {
        System.out.print("¿Con que nombre quieres guardar la partida? (ENTER para '"
                + defaultName + "', 0 para cancelar): ");
        if (!scanner.hasNextLine()) {
            running = false;
            return null;
        }
        String input = scanner.nextLine().trim();
        if ("0".equals(input)) {
            return null;
        }
        if (input.isEmpty()) {
            return defaultName;
        }
        return input;
    }

    @Override
    public boolean confirmOverwriteSave(String fileName) {
        System.out.println("Ya existe una partida guardada llamada '" + fileName + "'.");
        System.out.println("¿Deseas sobrescribirla?");
        System.out.println("1. Si");
        System.out.println("2. No");
        return readChoice(1, 2) == 1 && running;
    }

    @Override
    public void showCoinResult(String starterName) {
        System.out.println("La moneda favorece a " + starterName + ".");
        pauseAndClear("Presiona ENTER para continuar.");
    }

    @Override
    public void showPreparation(String playerName) {
        pauseAndClear("Preparacion de " + playerName + ". Entregale la consola y presiona ENTER.");
        System.out.println("\nPreparacion del campo: \n" + playerName);
    }

    @Override
    public void showTurnChange(String playerName) {
        pauseAndClear("Turno de " + playerName + ". Entregale la consola y presiona ENTER.");
    }

//comprobar ganador y finalizar partida
    @Override
    public void announceWinner(String winnerName, String reason) {
        matchOver = true;
        System.out.println("\n" + reason);
        System.out.println("¡Felicidades " + winnerName + ", ganas el duelo!");
    }

    @Override
    public void showLoadedGame(Game game) {
        this.game = game;
        matchOver = false;
        System.out.println("Partida cargada desde el archivo.");
    }

//Campo de juego y mano
    private void showField() {
        Player current = game.getCurrentPlayer();
        Player opponent = game.getOpponentOf(current);

        System.out.println("\n");
        System.out.println("TURNO " + game.getTurnNumber() + " — " + current.getName());
        System.out.println("\n");
        showPlayerField("RIVAL", opponent);
        showPlayerField("TU CAMPO", current);
        System.out.println("Punto de: " + current.getName() + ": " + current.getPrizePoints() + "/3");
        System.out.println("Energia disponible: " + current.getAvailableEnergy());
        showCurrentHand(current);
    }

    private void showPlayerField(String label, Player player) {
        System.out.println("\n--- " + label + " (" + player.getName() + ") ---");
        System.out.println("Puntos de: " + player.getName() + ": " + player.getPrizePoints() + "/3");
        PokemonCard activePokemon = player.getActivePokemon();
        if (activePokemon == null) {
            System.out.println("[Activo] ninguno");
        } else {
            System.out.println("[Activo] " + activePokemon
                    + " | Energia adjunta: " + activePokemon.getAttachedEnergy());
        }

        for (PokemonCard pokemon : player.getBank()) {
            System.out.println("[Banca] " + pokemon
                    + " | Energia adjunta: " + pokemon.getAttachedEnergy());
        }
    }

    private void showCurrentHand(Player player) {
        System.out.println("\n--- Mano de " + player.getName()
                + " (" + player.getHand().size() + " cartas) ---");
        for (int i = 0; i < player.getHand().getCards().size(); i++) {
            System.out.println((i + 1) + ". " + player.getHand().getCard(i).getName());
        }
    }

//captura de entrada y manejo de errores

    private int readChoice(int minimum, int maximum) {

        while (running) {
            if (!scanner.hasNextLine()) {
                running = false;
                return minimum;
            }

            String input = scanner.nextLine().trim();
            try {
                int choice = Integer.parseInt(input);
                if (choice >= minimum && choice <= maximum) {
                    return choice;
                }
            } catch (NumberFormatException exception) {
                System.out.println("Ingresa un numero valido.");
                System.out.println("Ingresa una opcion:");
                continue;
            }
            System.out.println("Elige un numero entre " + minimum + " y " + maximum + ".");
            System.out.println("Ingresa una opcion:");
        }
        return minimum;
    }

//metodos para esperar y limpiar la consola

    private void pauseAndClear(String message) {
        System.out.println("\n" + message);
        if (scanner.hasNextLine()) {
            scanner.nextLine();
            clearConsole();
        } else {
            running = false;
        }
    }

    private void clearConsole() {
        if (!System.getProperty("os.name").startsWith("Windows")) {
            System.out.print("\033[H\033[2J");
            System.out.flush();
        } else {
            for (int line = 0; line < 40; line++) {
                System.out.println();
            }
        }
    }
}
