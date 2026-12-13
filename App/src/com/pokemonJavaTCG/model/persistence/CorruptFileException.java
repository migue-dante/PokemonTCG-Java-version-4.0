package com.pokemonJavaTCG.model.persistence;

public class CorruptFileException extends Exception {

    public CorruptFileException(String message) {
        super(message);
    }
}