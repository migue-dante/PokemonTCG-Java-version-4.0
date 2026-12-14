package com.pokemonJavaTCG.model.persistence;

public class SaveGameNotFoundException extends Exception {

    public SaveGameNotFoundException(String message) {
        super(message);
    }
}
