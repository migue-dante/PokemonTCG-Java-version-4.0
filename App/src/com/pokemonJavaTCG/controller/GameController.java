package com.pokemonJavaTCG.controller;

import com.pokemonJavaTCG.model.battlesystem.Deck;
import com.pokemonJavaTCG.model.battlesystem.DeckFactory;
import com.pokemonJavaTCG.model.battlesystem.Game;
import com.pokemonJavaTCG.model.battlesystem.Hand;
import com.pokemonJavaTCG.model.battlesystem.InvalidActionException;
import com.pokemonJavaTCG.model.battlesystem.InvalidDeckException;
import com.pokemonJavaTCG.model.battlesystem.Player;
import com.pokemonJavaTCG.model.cards.AbstractCard;
import com.pokemonJavaTCG.model.cards.Attack;
import com.pokemonJavaTCG.model.cards.PokemonCard;
import com.pokemonJavaTCG.model.cards.Type;
import com.pokemonJavaTCG.model.persistence.CorruptFileException;
import com.pokemonJavaTCG.model.persistence.DeckRepository;
import com.pokemonJavaTCG.model.persistence.GameRepository;
import com.pokemonJavaTCG.model.persistence.SaveGameNotFoundException;
import com.pokemonJavaTCG.view.GameView;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class GameController {

    public static final String SAVED_DECK = "Mazo guardado";
    private static final String GAME_FILE = "data/partida.txt";
    private static final String DECKS_FILE = "data/mazos.csv";

    private final GameView view;
    private final GameRepository gameRepository = new GameRepository(GAME_FILE);
    private final DeckRepository deckRepository = new DeckRepository(DECKS_FILE);
    private Game game;

    public GameController(GameView view) {
        this.view = view;
    }

    public void start() {
        view.start(this);
    }

    // Crear partida
    public boolean startMatch(String playerOneName, String playerOneDeck, String playerTwoName, String playerTwoDeck) {
        Player playerOne;
        Player playerTwo;
        try {
            playerOne = createPlayer(playerOneName, playerOneDeck);
            playerTwo = createPlayer(playerTwoName, playerTwoDeck);
        } catch (InvalidDeckException e) {
            view.showError("Mazo invalido: " + e.getMessage());
            return false;
        } catch (CorruptFileException e) {
            view.showError("El archivo de mazos esta dañado: " + e.getMessage());
            return false;
        }
        saveDeck(playerOne);
        saveDeck(playerTwo);
        game = new Game(playerOne, playerTwo);

        Player starter = game.flipCoinToStart();
        game.setCurrentPlayer(starter);
        view.showCoinResult(starter.getName());
        return true;
    }

    // Guardar partida
    public void saveGame() {
        if (!isPlaying()) {
            view.showError("No hay una partida en curso para guardar.");
            return;
        }
        String suggested = buildDefaultSaveName();
        String chosenName = view.askSaveGameName(suggested);
        if (chosenName == null) {
            return;
        }
        String normalized = gameRepository.normalizeFileName(chosenName);
        if (normalized == null) {
            view.showError("Nombre inválido. Usa solo letras, números, espacios, guiones o guion bajo.");
            return;
        }
        if (gameRepository.existsSavedGame(normalized) && !view.confirmOverwriteSave(normalized)) {
            return;
        }
        try {
            String savedPath = gameRepository.saveGame(game, normalized);
            view.showMessage("Partida guardada en " + savedPath + ".");
        } catch (IOException e) {
            view.showError("No se pudo guardar la partida: " + e.getMessage());
        }
    }

    private String buildDefaultSaveName() {
        String p1 = game.getPlayerOne().getName().replaceAll("[^a-zA-Z0-9_\\-]", "");
        String p2 = game.getPlayerTwo().getName().replaceAll("[^a-zA-Z0-9_\\-]", "");
        if (p1.isEmpty() || p2.isEmpty()) {
            return "partida";
        }
        return p1 + "_vs_" + p2;
    }

    // Cargar partida
    public boolean loadGame() {
        List<String> savedGames = gameRepository.listSavedGames();
        String selectedFile = null;
        if (!savedGames.isEmpty()) {
            selectedFile = view.chooseSavedGame(savedGames);
            if (selectedFile == null) {
                return false;
            }
        }
        try {
            game = selectedFile == null
                    ? gameRepository.loadGame()
                    : gameRepository.loadGame(selectedFile);
        } catch (SaveGameNotFoundException e) {
            view.showError("No hay ninguna partida guardada todavia.");
            return false;
        } catch (CorruptFileException e) {
            view.showError("La partida guardada esta dañada: " + e.getMessage());
            return false;
        }
        view.showLoadedGame(game);
        view.showEvent("Partida cargada. Turno " + game.getTurnNumber() + ": juega "
                + game.getCurrentPlayer().getName() + ".");
        view.showState(game);
        return true;
    }

    // Manos y campo inicial
    public void setupField() {
        if (game == null) {
            return;
        }
        if (!game.prepareInitialHands()) {
            view.showError("No se pudieron repartir las manos iniciales.");
            return;
        }

        Player playerOne = game.getPlayerOne();
        Player playerTwo = game.getPlayerTwo();
        view.showEvent("Empieza la partida: " + playerOne.getName() + " contra " + playerTwo.getName() + ".");
        chooseInitialField(playerOne);
        chooseInitialField(playerTwo);
        view.showEvent(game.getCurrentPlayer().getName() + " ganó la moneda y juega primero.");
        beginTurn();
    }

    public boolean attachEnergy(PokemonCard pokemon) {
        if (!isPlaying()) {
            return false;
        }
        Player current = game.getCurrentPlayer();
        try {
            current.attachEnergy(pokemon);
        } catch (InvalidActionException e) {
            view.showError(e.getMessage());
            return false;
        }
        view.showEvent(current.getName() + " adjunta una energía a " + pokemon.getName() + ".");
        view.showState(game);
        return true;
    }

    public boolean placeOnBench(PokemonCard pokemon) {
        if (!isPlaying()) {
            return false;
        }
        Player current = game.getCurrentPlayer();
        try {
            current.placeOnBench(pokemon);
        } catch (InvalidActionException e) {
            view.showError(e.getMessage());
            return false;
        }
        view.showEvent(current.getName() + " pone a " + pokemon.getName() + " en la banca.");
        view.showState(game);
        return true;
    }

    public boolean playCard(AbstractCard card) {
        if (!isPlaying()) {
            return false;
        }
        Player current = game.getCurrentPlayer();
        try {
            current.validatePlayCard(card);

            // Misty pide objetivo
            PokemonCard target = null;
            if ("Misty".equals(card.getName())) {
                ArrayList<PokemonCard> waterPokemon = getWaterPokemonInPlay(current);
                if (waterPokemon.isEmpty()) {
                    view.showError("No tienes Pokémon de Agua en juego para usar Misty.");
                    return false;
                }
                target = view.choosePokemon("¿A qué Pokémon de Agua le das la energía?", waterPokemon, true);
                if (target == null) {
                    return false;
                }
            }
            current.playPlayableCard(card, game, target);
        } catch (InvalidActionException e) {
            view.showError(e.getMessage());
            return false;
        }
        view.showEvent(current.getName() + " juega " + card.getName() + ".");
        view.showState(game);
        return true;
    }

    public boolean retreat() {
        if (!isPlaying()) {
            return false;
        }
        Player current = game.getCurrentPlayer();
        PokemonCard active = current.getActivePokemon();
        PokemonCard replacement;
        try {
            current.validateCanRetreat();
            replacement = view.choosePokemon("Selecciona el Pokémon de la banca que será el nuevo activo."
                    + "\n" + active.getName() + " volverá a tu mano; costo: "
                    + current.getActiveRetreatCost() + " energía(s).",
                    new ArrayList<>(current.getBank()), true);
            if (replacement == null) {
                return false;
            }
            current.retreatActive(replacement);
        } catch (InvalidActionException e) {
            view.showError(e.getMessage());
            return false;
        }
        view.showEvent(current.getName() + " devuelve a " + active.getName() + " a su mano y "
                + replacement.getName() + " pasa a ser el Pokémon activo.");
        view.showState(game);
        return true;
    }

    public boolean attack() {
        if (!isPlaying()) {
            return false;
        }
        Player current = game.getCurrentPlayer();
        Player opponent = game.getOpponentOf(current);
        PokemonCard attacker = current.getActivePokemon();
        PokemonCard defender = opponent.getActivePokemon();
        Attack attack;
        int damage;
        int pointsBefore = current.getPrizePoints();
        try {
            current.validateCanAttack(opponent);
            attack = view.chooseAttack(attacker);
            if (attack == null) {
                return false;
            }
            damage = current.getAttackDamage(opponent, attack);
            current.attackOpponent(opponent, attack);
        } catch (InvalidActionException e) {
            view.showError(e.getMessage());
            return false;
        }

        // Armar resultado
        String result = attacker.getName() + " usó " + attack.getName() + " y le hizo " + damage
                + " de daño a " + defender.getName() + ".";
        if (damage > attack.getBaseDamage()) {
            result += "\n¡Es débil a este tipo: +" + (damage - attack.getBaseDamage()) + " de daño!";
        }
        if (defender.isDefeated()) {
            int pointsWon = current.getPrizePoints() - pointsBefore;
            result += "\n" + defender.getName() + " fue derrotado. " + current.getName() + " gana "
                    + pointsWon + " punto(s) de premio.";
        }
        view.showMessage(result);
        view.showState(game);

        if (finishIfOver()) {
            return true;
        }
        if (opponent.getActivePokemon() == null) {
            promoteAfterKnockout(opponent);
            view.showState(game);
        }
        return true;
    }

    public boolean evolve(PokemonCard target) {
        if (!isPlaying()) {
            return false;
        }
        Player current = game.getCurrentPlayer();
        if (target == null) {
            view.showError("Elige uno de tus Pokémon para evolucionarlo.");
            return false;
        }
        PokemonCard evolution = findEvolutionInHand(current, target);
        if (evolution == null) {
            view.showError("No tienes en la mano una evolución de " + target.getName() + ".");
            return false;
        }
        try {
            current.evolvePokemon(evolution, target);
        } catch (InvalidActionException e) {
            view.showError(e.getMessage());
            return false;
        }
        view.showEvent(target.getName() + " evolucionó a " + evolution.getName() + ".");
        view.showState(game);
        return true;
    }

    public void endTurn() {
        if (!isPlaying()) {
            return;
        }
        Player current = game.getCurrentPlayer();
        if (current.getActivePokemon() == null) {
            view.showError("No puedes pasar el turno sin un Pokémon activo.");
            return;
        }

        view.showEvent(current.getName() + " pasó el turno.");
        game.endTurn();
        beginTurn();
    }

    // Inicio de turno
    private void beginTurn() {
        view.showTurnChange(game.getCurrentPlayer().getName());
        if (!game.startTurn()) {
            finishIfOver();
            return;
        }
        view.showEvent("Turno " + game.getTurnNumber() + ": " + game.getCurrentPlayer().getName()
                + " roba una carta.");
        view.showState(game);
    }

    private void chooseInitialField(Player player) {
        view.showPreparation(player.getName());

        PokemonCard active = null;
        while (active == null) {
            active = view.choosePokemon(player.getName() + ", elige tu Pokémon activo:",
                    player.getHand().getBasicPokemonCards(), false);
        }
        player.selectInitialActivePokemon(active);

        // Banca opcional
        while (player.getBank().size() < 2 && !player.getHand().getBasicPokemonCards().isEmpty()) {
            PokemonCard benchPokemon = view.choosePokemon(player.getName()
                    + ", ¿quieres poner un Pokémon en la banca?", player.getHand().getBasicPokemonCards(), true);
            if (benchPokemon == null) {
                break;
            }
            try {
                player.placeOnBench(benchPokemon);
            } catch (InvalidActionException e) {
                view.showError(e.getMessage());
            }
        }
    }

    private void promoteAfterKnockout(Player player) {
        PokemonCard newActive = null;
        while (newActive == null) {
            newActive = view.choosePokemon(player.getName() + ", elige tu nuevo Pokémon activo:",
                    new ArrayList<>(player.getBank()), false);
        }
        player.promotePokemon(newActive);
        view.showEvent(player.getName() + " sube a " + newActive.getName() + " como Pokémon activo.");
    }

    // Revisar ganador
    private boolean finishIfOver() {
        if (!game.checkWinner()) {
            return false;
        }
        Player winner = game.getWinner();
        Player loser = game.getOpponentOf(winner);
        view.showState(game);
        view.announceWinner(winner.getName(), getVictoryText(winner, loser));
        return true;
    }

    private String getVictoryText(Player winner, Player loser) {
        switch (game.getVictoryReason()) {
            case PRIZE_POINTS:
                return winner.getName() + " consiguió 3 puntos de premio.";
            case NO_POKEMON_IN_PLAY:
                return loser.getName() + " se quedó sin Pokémon en juego.";
            case EMPTY_DECK:
                return loser.getName() + " no pudo robar carta porque su mazo está vacío.";
            default:
                return "";
        }
    }

    private boolean isPlaying() {
        return game != null && game.getCurrentPlayer() != null && !game.isFinished();
    }

    private Player createPlayer(String name, String deckName) throws InvalidDeckException, CorruptFileException {
        Deck deck;
        String deckType = deckName;
        if (SAVED_DECK.equals(deckName)) {
            deck = DeckFactory.createDeckFromNames(deckRepository.loadCards(name));
            deckType = deckRepository.loadEnergy(name);
        } else {
            deck = createDeck(deckName);
        }
        if (deck == null) {
            throw new InvalidDeckException("No se pudo armar el mazo " + deckName);
        }
        Player player = new Player(name, deck, new Hand(), new ArrayList<>(), null, (byte) 0, (byte) 0);
        player.setDeckType(deckType);
        return player;
    }

    // Guardar mazo del jugador
    private void saveDeck(Player player) {
        List<String> names = new ArrayList<>();
        for (AbstractCard card : player.getDeck().getCards()) {
            names.add(card.getName());
        }
        try {
            deckRepository.saveDeck(player.getName(), names, player.getDeckType());
        } catch (IOException | CorruptFileException e) {
            view.showError("No se pudo guardar el mazo de " + player.getName() + ": " + e.getMessage());
        }
    }

    private Deck createDeck(String deckName) {
        if ("Agua".equals(deckName)) {
            return DeckFactory.createWaterDeck();
        }
        if ("Eléctrico".equals(deckName)) {
            return DeckFactory.createElectricDeck();
        }
        if ("Psíquico".equals(deckName)) {
            return DeckFactory.createPsychicDeck();
        }
        return DeckFactory.createFireDeck();
    }

    private ArrayList<PokemonCard> getWaterPokemonInPlay(Player player) {
        ArrayList<PokemonCard> waterPokemon = new ArrayList<>();
        if (player.getActivePokemon() != null && player.getActivePokemon().getType() == Type.WATER) {
            waterPokemon.add(player.getActivePokemon());
        }
        for (PokemonCard pokemon : player.getBank()) {
            if (pokemon.getType() == Type.WATER) {
                waterPokemon.add(pokemon);
            }
        }
        return waterPokemon;
    }

    private PokemonCard findEvolutionInHand(Player player, PokemonCard target) {
        for (AbstractCard card : player.getHand().getCards()) {
            if (card instanceof PokemonCard
                    && target.getName().equals(((PokemonCard) card).getEvolvesFrom())) {
                return (PokemonCard) card;
            }
        }
        return null;
    }
}
