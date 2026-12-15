package com.pokemonJavaTCG.model.battlesystem;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import com.pokemonJavaTCG.model.cards.AbstractCard;
import com.pokemonJavaTCG.model.cards.ObjectCatalog;
import com.pokemonJavaTCG.model.cards.ObjectCard;
import com.pokemonJavaTCG.model.cards.PokemonCard;
import com.pokemonJavaTCG.model.cards.PokemonCatalog;
import com.pokemonJavaTCG.model.cards.TrainerCard;
import com.pokemonJavaTCG.model.cards.TrainerCatalog;

public final class DeckFactory {

    private DeckFactory() {
    }

    public static Deck createValidatedDeck(ArrayList<AbstractCard> cards) {
        if (cards == null || cards.contains(null)) {
            return null;
        }

        Deck deck = new Deck(cards);
        if (!deck.validateDeck()) {
            return null;
        }
        return deck;
    }

    
    public static Deck createRandomDeck(ArrayList<String> availableCardNames) {
        if (availableCardNames == null) {
            return null;
        }

        ArrayList<AbstractCard> firstCopies = new ArrayList<>();
        ArrayList<AbstractCard> secondCopies = new ArrayList<>();
        ArrayList<AbstractCard> basicCopies = new ArrayList<>();
        Set<String> processedNames = new HashSet<>();

        for (String cardName : availableCardNames) {
            if (cardName == null || cardName.trim().isEmpty()) {
                return null;
            }
            if (!processedNames.add(cardName)) {
                continue;
            }

            AbstractCard firstCopy = createCardByName(cardName);
            AbstractCard secondCopy = createCardByName(cardName);
            if (firstCopy == null || secondCopy == null) {
                return null;
            }
            
            // Garantiza que el catálogo creó dos objetos diferentes en memoria
            if (firstCopy == secondCopy) {
                return null;
            }

            firstCopies.add(firstCopy);
            secondCopies.add(secondCopy);

            if (firstCopy instanceof PokemonCard) {
                PokemonCard pokemon = (PokemonCard) firstCopy;
                if (pokemon.isBasicPokemon()) {
                    basicCopies.add(firstCopy);
                    basicCopies.add(secondCopy);
                }
            }
        }

        // Verifica que cumpla con los requisitos mínimos del RF4 antes de mezclar
        if (basicCopies.size() < 6 || firstCopies.size() + secondCopies.size() < 20) {
            return null;
        }

        Collections.shuffle(basicCopies);
        ArrayList<AbstractCard> deckCards = new ArrayList<>();
        
        // Aseguramos primero los 6 Pokémon básicos
        for (int i = 0; i < 6; i++) {
            AbstractCard basic = basicCopies.get(i);
            deckCards.add(basic);
            firstCopies.remove(basic);
            secondCopies.remove(basic);
        }

        // Rellenamos el resto hasta llegar a 20 cartas
        ArrayList<AbstractCard> remainingCopies = new ArrayList<>(firstCopies);
        remainingCopies.addAll(secondCopies);
        Collections.shuffle(remainingCopies);
        int cardsNeeded = 20 - deckCards.size();
        for (int i = 0; i < cardsNeeded; i++) {
            deckCards.add(remainingCopies.get(i));
        }
        Collections.shuffle(deckCards);

        // Retornará el Deck válido, o null si falla la validación final
        return createValidatedDeck(deckCards);
    }

    public static Deck createFireDeck() {
        ArrayList<String> cardNames = new ArrayList<>();
        cardNames.add("Charmander");
        cardNames.add("Charmeleon");
        cardNames.add("Charizard");
        cardNames.add("Moltres ex");
        cardNames.add("Growlithe");
        cardNames.add("Arcanine");
        cardNames.add("Pocion");
        cardNames.add("Poke Ball");
        cardNames.add("Turbo Velocidad");
        cardNames.add("Investigacion del Profesor");
        return createRandomDeck(cardNames);
    }

    public static Deck createWaterDeck() {
        ArrayList<String> cardNames = new ArrayList<>();
        cardNames.add("Squirtle");
        cardNames.add("Wartortle");
        cardNames.add("Blastoise");
        cardNames.add("Magikarp");
        cardNames.add("Gyarados");
        cardNames.add("Articuno ex");
        cardNames.add("Psyduck");
        cardNames.add("Golduck");
        cardNames.add("Poke Ball");
        cardNames.add("Misty");
        return createRandomDeck(cardNames);
    }

    public static Deck createElectricDeck() {
        ArrayList<String> cardNames = new ArrayList<>();
        cardNames.add("Pikachu");
        cardNames.add("Raichu");
        cardNames.add("Zapdos ex");
        cardNames.add("Electabuzz");
        cardNames.add("Jigglypuff");
        cardNames.add("Wigglytuff");
        cardNames.add("Snorlax");
        cardNames.add("Pocion");
        cardNames.add("Poke Ball");
        cardNames.add("Investigacion del Profesor");
        return createRandomDeck(cardNames);
    }

    public static Deck createPsychicDeck() {
        ArrayList<String> cardNames = new ArrayList<>();
        cardNames.add("Mewtwo ex");
        cardNames.add("Gastly");
        cardNames.add("Haunter");
        cardNames.add("Gengar");
        cardNames.add("Jigglypuff");
        cardNames.add("Wigglytuff");
        cardNames.add("Snorlax");
        cardNames.add("Pocion");
        cardNames.add("Turbo Velocidad");
        cardNames.add("Investigacion del Profesor");
        return createRandomDeck(cardNames);
    }

    // mazo desde nombres guardados
    public static Deck createDeckFromNames(List<String> cardNames) throws InvalidDeckException {
        if (cardNames == null || cardNames.isEmpty()) {
            throw new InvalidDeckException("No hay un mazo guardado");
        }
        ArrayList<AbstractCard> cards = new ArrayList<>();
        for (String cardName : cardNames) {
            AbstractCard card = createCardByName(cardName.trim());
            if (card == null) {
                throw new InvalidDeckException("Carta desconocida: " + cardName);
            }
            cards.add(card);
        }
        Deck deck = new Deck(cards);
        if (!deck.validateDeck()) {
            throw new InvalidDeckException("El mazo debe tener 20 cartas, maximo 2 copias y 6 basicos");
        }
        deck.shuffle();
        return deck;
    }

    private static AbstractCard createCardByName(String cardName) {
        AbstractCard card = PokemonCatalog.createCardByName(cardName);
        if (card != null) {
            return card;
        }
        ObjectCard objectCard = ObjectCatalog.createCardByName(cardName);
        if (objectCard != null) {
            return objectCard;
        }
        TrainerCard trainerCard = TrainerCatalog.createCardByName(cardName);
        return trainerCard;
    }
}