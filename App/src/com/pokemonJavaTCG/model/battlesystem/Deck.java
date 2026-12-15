package com.pokemonJavaTCG.model.battlesystem;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Queue;

import com.pokemonJavaTCG.model.cards.AbstractCard;
import com.pokemonJavaTCG.model.cards.PokemonCard;

public class Deck {

    private final Queue<AbstractCard> cardsDeck = new ArrayDeque<>();

    public Deck() {
    }

    public Deck(ArrayList<AbstractCard> cards) {
        replaceCards(cards);
    }

    // Copia en orden de robo. La primera carta es la siguiente en salir.
    public List<AbstractCard> getCards() {
        return new ArrayList<>(cardsDeck);
    }

    public void setCards(ArrayList<AbstractCard> cards) {
        replaceCards(cards);
    }

    public void initializeDeck(ArrayList<AbstractCard> cards) {
        replaceCards(cards);
    }

    private void replaceCards(List<AbstractCard> cards) {
        if (cards != null && cards.contains(null)) {
            throw new IllegalArgumentException("El mazo contiene una carta nula.");
        }
        cardsDeck.clear();
        if (cards != null) {
            cardsDeck.addAll(cards);
        }
    }

    public boolean isEmpty() {
        return cardsDeck.isEmpty();
    }

    public int size() {
        return cardsDeck.size();
    }

    public void shuffle() {
        List<AbstractCard> shuffled = getCards();
        Collections.shuffle(shuffled);
        replaceCards(shuffled);
    }

    public AbstractCard drawCard() {
        return cardsDeck.poll();
    }

    public PokemonCard drawBasicPokemon() {
        Iterator<AbstractCard> iterator = cardsDeck.iterator();
        while (iterator.hasNext()) {
            AbstractCard card = iterator.next();
            if (card instanceof PokemonCard pokemon && pokemon.isBasicPokemon()) {
                iterator.remove();
                return pokemon;
            }
        }
        return null;
    }

    public boolean validateDeck() {
        if (cardsDeck.size() != 20) {
            return false;
        }

        Map<String, Integer> copiesByName = new HashMap<>();
        int basicPokemonCount = 0;

        for (AbstractCard card : cardsDeck) {
            int copies = copiesByName.merge(card.getName(), 1, Integer::sum);
            if (copies > 2) {
                return false;
            }

            if (card instanceof PokemonCard pokemon && pokemon.isBasicPokemon()) {
                basicPokemonCount++;
            }
        }

        return basicPokemonCount >= 6;
    }

   //mulligan
    public ArrayList<AbstractCard> dealInitialHand() {
        ArrayList<AbstractCard> initialHand = new ArrayList<>();
        boolean hasBasicPokemon = false;

        do {
            // Devolver cartas tomadas previamente si fue mulligan
            cardsDeck.addAll(initialHand);
            initialHand.clear();
            hasBasicPokemon = false;

            // Barajar mazo antes de repartir
            shuffle();

            // Robar 5 cartas
            for (int i = 0; i < 5; i++) {
                if (!cardsDeck.isEmpty()) {
                    AbstractCard drawn = drawCard();
                    initialHand.add(drawn);
                    if (drawn instanceof PokemonCard) {
                        PokemonCard pokemon = (PokemonCard) drawn;
                        if (pokemon.isBasicPokemon()) {
                            hasBasicPokemon = true;
                        }
                    }
                }
            }
        } while (!hasBasicPokemon && !cardsDeck.isEmpty());

        return initialHand;
    }

    public void doMulligan() {//forzar un remezclado y repartir una nueva mano inicial
        dealInitialHand();
    }
}
