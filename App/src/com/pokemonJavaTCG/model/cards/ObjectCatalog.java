package com.pokemonJavaTCG.model.cards;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

public final class ObjectCatalog {

    private static final Map<String, Supplier<ObjectCard>> CARD_FACTORIES = new HashMap<>();

    static {
        CARD_FACTORIES.put("Pocion", ObjectCatalog::createPotion);
        CARD_FACTORIES.put("Poke Ball", ObjectCatalog::createPokeBall);
        CARD_FACTORIES.put("Turbo Velocidad", ObjectCatalog::createSpeedBoost);
    }

    private ObjectCatalog() {
    }

    public static ObjectCard createPotion() {
        return new PotionCard();
    }

    public static ObjectCard createPokeBall() {
        return new PokeBallCard();
    }

    public static ObjectCard createSpeedBoost() {
        return new SpeedBoostCard();
    }

    public static ArrayList<ObjectCard> createAllObjectCards() {
        ArrayList<ObjectCard> cards = new ArrayList<>();
        cards.add(createPotion());
        cards.add(createPokeBall());
        cards.add(createSpeedBoost());
        return cards;
    }

    public static ObjectCard createCardByName(String cardName) {
        if (cardName == null) {
            return null;
        }
        Supplier<ObjectCard> factory = CARD_FACTORIES.get(cardName);
        if (factory == null) {
            return null;
        }
        return factory.get();
    }
}
