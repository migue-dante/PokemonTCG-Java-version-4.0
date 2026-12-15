package com.pokemonJavaTCG.view;

import com.pokemonJavaTCG.controller.GameController;
import com.pokemonJavaTCG.model.battlesystem.Game;
import com.pokemonJavaTCG.model.cards.Attack;
import com.pokemonJavaTCG.model.cards.PokemonCard;
import java.util.List;

public interface GameView {

    void start(GameController controller);

    void showState(Game game);

    // Aviso importante
    void showMessage(String message);

    // Queda en el registro
    void showEvent(String message);

    // Acción no permitida
    void showError(String message);

    PokemonCard choosePokemon(String message, List<PokemonCard> options, boolean canCancel);

    Attack chooseAttack(PokemonCard attacker);

    String chooseSavedGame(List<String> savedGames);

    String askSaveGameName(String defaultName);

    boolean confirmOverwriteSave(String fileName);

    void showCoinResult(String starterName);

    void showPreparation(String playerName);

    void showTurnChange(String playerName);

    void announceWinner(String winnerName, String reason);

    // Partida cargada de archivo
    void showLoadedGame(Game game);
}
