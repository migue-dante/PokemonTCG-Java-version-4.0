package com.pokemonJavaTCG.model.cards;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

public final class TrainerCatalog {

    private static final Map<String, Supplier<TrainerCard>> CARD_FACTORIES = new HashMap<>();

    static {
        CARD_FACTORIES.put("Investigacion del Profesor", TrainerCatalog::createProfessorResearch);
        CARD_FACTORIES.put("Misty", TrainerCatalog::createMisty);
    }

    private TrainerCatalog() {
    }

    public static TrainerCard createProfessorResearch() {
        return new ProfessorResearchCard();
    }

    public static TrainerCard createMisty() {
        return new MistyCard();
    }

    public static ArrayList<TrainerCard> createAllTrainerCards() {
        ArrayList<TrainerCard> cards = new ArrayList<>();
        cards.add(createProfessorResearch());
        cards.add(createMisty());
        return cards;
    }

    public static TrainerCard createCardByName(String cardName) {
        if (cardName == null) {
            return null;
        }
        Supplier<TrainerCard> factory = CARD_FACTORIES.get(cardName);
        if (factory == null) {
            return null;
        }
        return factory.get();
    }
}
