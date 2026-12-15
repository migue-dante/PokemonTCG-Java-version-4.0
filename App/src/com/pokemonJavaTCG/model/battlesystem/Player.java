package com.pokemonJavaTCG.model.battlesystem;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import com.pokemonJavaTCG.model.cards.AbstractCard;
import com.pokemonJavaTCG.model.cards.Attack;
import com.pokemonJavaTCG.model.cards.Activable;
import com.pokemonJavaTCG.model.cards.PokemonCard;
import com.pokemonJavaTCG.model.cards.TrainerCard;
import com.pokemonJavaTCG.model.cards.Type;

public class Player {

    private String name;
    private Deck deck;
    private Hand hand;
    private ArrayList<PokemonCard> bank;
    private PokemonCard activePokemon;
    private byte prizePoints;
    private byte availableEnergy;
    private boolean hasAttacked;
    private boolean canAttackThisTurn;
    private boolean hasPlayedTrainer;
    private boolean activeRetreatCostReduced;
    private byte turnsStarted;
    // Dos copias con el mismo nombre pueden haber entrado en turnos distintos.
    private final Set<PokemonCard> pokemonEligibleToEvolve;
    // Pila de descarte LIFO: la ultima carta descartada queda en el tope.
    private final Deque<AbstractCard> discardPile;
    private String deckType;

    public Player(String name, Deck deck, Hand hand, ArrayList<PokemonCard> bank, PokemonCard activePokemon,
            byte prizePoints, byte availableEnergy) {
        this.name = name;
        this.deck = deck;
        this.hand = hand;
        if (bank == null) {
            this.bank = new ArrayList<>();
        } else {
            this.bank = bank;
        }
        this.activePokemon = activePokemon;
        this.prizePoints = prizePoints;
        this.availableEnergy = availableEnergy;
        this.pokemonEligibleToEvolve = new HashSet<>();
        this.discardPile = new ArrayDeque<>();
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDeckType() {
        return deckType;
    }

    public void setDeckType(String deckType) {
        this.deckType = deckType;
    }

    public Deck getDeck() {
        return deck;
    }

    public void setDeck(Deck deck) {
        this.deck = deck;
    }

    public Hand getHand() {
        return hand;
    }

    public void setHand(Hand hand) {
        this.hand = hand;
    }

    public ArrayList<PokemonCard> getBank() {
        return bank;
    }

    public void setBank(ArrayList<PokemonCard> bank) {
        if (bank != null) {
            this.bank = bank;
        }
    }

    public PokemonCard getActivePokemon() {
        return activePokemon;
    }

    public void setActivePokemon(PokemonCard activePokemon) {
        this.activePokemon = activePokemon;
    }

    public byte getPrizePoints() {
        return prizePoints;
    }

    public void setPrizePoints(byte prizePoints) {
        this.prizePoints = prizePoints;
    }

    public byte getAvailableEnergy() {
        return availableEnergy;
    }

    public void setAvailableEnergy(byte availableEnergy) {
        this.availableEnergy = availableEnergy;
    }

    public boolean hasAttacked() {
        return hasAttacked;
    }

    // setters para cargar partida
    public void setHasAttacked(boolean hasAttacked) {
        this.hasAttacked = hasAttacked;
    }

    public void setHasPlayedTrainer(boolean hasPlayedTrainer) {
        this.hasPlayedTrainer = hasPlayedTrainer;
    }

    public void setCanAttackThisTurn(boolean canAttackThisTurn) {
        this.canAttackThisTurn = canAttackThisTurn;
    }

    public void setTurnsStarted(byte turnsStarted) {
        this.turnsStarted = turnsStarted;
    }

    public byte getTurnsStarted() {
        return turnsStarted;
    }

    public boolean isActiveRetreatCostReduced() {
        return activeRetreatCostReduced;
    }

    public void setActiveRetreatCostReduced(boolean activeRetreatCostReduced) {
        this.activeRetreatCostReduced = activeRetreatCostReduced;
    }

    public boolean isEligibleToEvolve(PokemonCard pokemon) {
        return pokemon != null && pokemonEligibleToEvolve.contains(pokemon);
    }

    public void markEligibleToEvolve(PokemonCard pokemon) {
        if (pokemon != null) {
            pokemonEligibleToEvolve.add(pokemon);
        }
    }

    public void discardCard(AbstractCard card) {
        if (card != null) {
            discardPile.push(card);
        }
    }

    public AbstractCard peekTopDiscard() {
        return discardPile.peek();
    }

    public List<AbstractCard> getDiscardPile() {
        return new ArrayList<>(discardPile);
    }

    public void setDiscardPile(List<AbstractCard> cards) {
        discardPile.clear();
        if (cards != null) {
            for (AbstractCard card : cards) {
                if (card != null) {
                    discardPile.addLast(card);
                }
            }
        }
    }

    public int getDiscardPileSize() {
        return discardPile.size();
    }
    public boolean selectInitialActivePokemon(PokemonCard pokemon) {
        if (activePokemon != null || pokemon == null || !pokemon.isBasicPokemon()
                || hand == null || !hand.getCards().contains(pokemon)) {
            return false;
        }

        hand.removeCard(pokemon);
        activePokemon = pokemon;
        return true;
    }

    public void prepareTurn(boolean canAttack) {
        if (turnsStarted < 2) {
            turnsStarted++;
        }

        availableEnergy = 1;
        hasAttacked = false;
        canAttackThisTurn = canAttack;
        hasPlayedTrainer = false;
        activeRetreatCostReduced = false;

        refreshEligibleToEvolve();
    }

    // quienes pueden evolucionar
    public void refreshEligibleToEvolve() {
        pokemonEligibleToEvolve.clear();
        if (turnsStarted > 1) {
            if (activePokemon != null) {
                pokemonEligibleToEvolve.add(activePokemon);
            }
            if (bank != null) {
                pokemonEligibleToEvolve.addAll(bank);
            }
        }
    }

    public void finishTurn() {
        activeRetreatCostReduced = false;
    }

    public boolean drawCard() {
        if (deck == null || hand == null) {
            return false;
        }

        AbstractCard drawnCard = deck.drawCard();
        if (drawnCard == null) {
            return false;
        }

        hand.addCard(drawnCard);
        return true;
    }

    // Revisa si la carta puede ir a la banca
    public void validatePlaceOnBench(PokemonCard card) throws InvalidActionException {
        if (card == null || hand == null || !hand.getCards().contains(card)) {
            throw new InvalidActionException("Esa carta no está en tu mano.");
        }
        if (!card.isBasicPokemon()) {
            throw new InvalidActionException(card.getName()
                    + " es una evolución: solo entra en juego evolucionando a un Pokémon.");
        }
        if (bank == null || bank.size() >= 2) {
            throw new InvalidActionException("Tu banca ya está llena (máximo 2 Pokémon).");
        }
    }

    public void placeOnBench(PokemonCard card) throws InvalidActionException {
        validatePlaceOnBench(card);
        hand.removeCard(card);
        bank.add(card);
    }

    // Revisa si puede adjuntar energía
    public void validateAttachEnergy(PokemonCard pokemon) throws InvalidActionException {
        if (availableEnergy <= 0) {
            throw new InvalidActionException("Ya usaste la energía de la zona en este turno.");
        }
        if (!isInPlay(pokemon)) {
            throw new InvalidActionException("Solo puedes adjuntar energía a tus Pokémon en juego.");
        }
    }

    public void attachEnergy(PokemonCard pokemon) throws InvalidActionException {
        validateAttachEnergy(pokemon);
        pokemon.setAttachedEnergy((byte) Math.min(Byte.MAX_VALUE, pokemon.getAttachedEnergy() + 1));
        availableEnergy--;
    }

    // Revisa si el activo se puede retirar
    public void validateCanRetreat() throws InvalidActionException {
        if (activePokemon == null) {
            throw new InvalidActionException("No tienes un Pokémon activo.");
        }
        if (bank == null || bank.isEmpty()) {
            throw new InvalidActionException("No tienes Pokémon en la banca para reemplazar a "
                    + activePokemon.getName() + ".");
        }
        if (hand == null) {
            throw new InvalidActionException("No tienes una mano disponible para recibir al Pokémon retirado.");
        }
        byte retreatCost = getActiveRetreatCost();
        if (activePokemon.getAttachedEnergy() < retreatCost) {
            throw new InvalidActionException(activePokemon.getName() + " necesita " + retreatCost
                    + " energía(s) para retirarse.");
        }
    }

    // Revisa el reemplazo elegido
    public void validateRetreat(PokemonCard replacement) throws InvalidActionException {
        validateCanRetreat();
        if (replacement == null || !bank.contains(replacement)) {
            throw new InvalidActionException("Elige uno de tus Pokémon de la banca.");
        }
    }

    public void retreatActive(PokemonCard replacement) throws InvalidActionException {
        validateRetreat(replacement);
        byte retreatCost = getActiveRetreatCost();
        activePokemon.setAttachedEnergy(
                (byte) Math.max(0, activePokemon.getAttachedEnergy() - retreatCost));
        bank.remove(replacement);
        pokemonEligibleToEvolve.remove(activePokemon);
        hand.addCard(activePokemon);
        activePokemon = replacement;
        activeRetreatCostReduced = false;
    }

    public boolean attackOpponent(Player opponent, short baseDamage, byte energyCost) {
        // Esta variante no recibe un ataque concreto; se trata como incoloro.
        return performAttack(opponent, baseDamage, energyCost, Type.COLORLESS);
    }

    private boolean performAttack(Player opponent, short baseDamage, byte energyCost, Type attackType) {
        if (opponent == null || opponent == this || baseDamage < 0 || energyCost < 0
                || activePokemon == null || opponent.activePokemon == null
                || !canAttackThisTurn || hasAttacked
                || activePokemon.getAttachedEnergy() < energyCost) {
            return false;
        }

        PokemonCard defendingPokemon = opponent.activePokemon;
        defendingPokemon.receiveDamage(baseDamage, attackType);
        hasAttacked = true;

        byte prizePoints = opponent.handleActivePokemonDefeat();
        if (prizePoints > 0) {
            awardPrizePoints(prizePoints);
        }
        return true;
    }

    // Revisa si puede atacar este turno
    public void validateCanAttack(Player opponent) throws InvalidActionException {
        if (activePokemon == null) {
            throw new InvalidActionException("No tienes un Pokémon activo para atacar.");
        }
        if (opponent == null || opponent == this || opponent.activePokemon == null) {
            throw new InvalidActionException("El rival no tiene un Pokémon activo.");
        }
        if (!canAttackThisTurn) {
            throw new InvalidActionException("El primer jugador no puede atacar en su primer turno.");
        }
        if (hasAttacked) {
            throw new InvalidActionException("Ya atacaste en este turno.");
        }
    }

    // Revisa el ataque elegido
    public void validateAttack(Player opponent, Attack attack) throws InvalidActionException {
        validateCanAttack(opponent);
        if (attack == null || !activePokemon.getAttacks().contains(attack)) {
            throw new InvalidActionException("Ese ataque no es de tu Pokémon activo.");
        }
        if (activePokemon.getAttachedEnergy() < attack.getEnergyCost()) {
            throw new InvalidActionException(activePokemon.getName() + " no tiene la energía necesaria para "
                    + attack.getName() + ".");
        }
    }

    // Calcula el daño que haría el ataque: daño base + 20 si el defensor es débil al tipo del ataque
    public int getAttackDamage(Player opponent, Attack attack) {
        if (opponent == null || opponent.activePokemon == null || attack == null) {
            return 0;
        }
        int damage = attack.getBaseDamage();
        if (opponent.activePokemon.getType().isWeakTo(attack.getEnergyType())) {
            damage += Type.WEAKNESS_BONUS;
        }
        return damage;
    }

    public boolean attackOpponent(Player opponent, Attack attack) throws InvalidActionException {
        validateAttack(opponent, attack);
        return performAttack(
                opponent, attack.getBaseDamage(), attack.getEnergyCost(), attack.getEnergyType());
    }
    
    private byte handleActivePokemonDefeat() {
        if (activePokemon == null || !activePokemon.isDefeated()) {
            return (byte) 0;
        }
        byte prizePoints = activePokemon.calculatePrizePoints();
        discardCard(activePokemon);
        activePokemon = null;
        return prizePoints;
    }

    public boolean promotePokemon(PokemonCard pokemon) {
        if (activePokemon != null || bank == null || pokemon == null) {
            return false;
        }

        int pokemonIndex = bank.indexOf(pokemon);
        if (pokemonIndex < 0) {
            return false;
        }

        activePokemon = bank.remove(pokemonIndex);
        return true;
    }

    
    public void playPlayableCard(AbstractCard card, Game game, PokemonCard target) throws InvalidActionException {
        validatePlayCard(card);
        Activable cardWithEffect = (Activable) card;
        boolean isSupportCard = card instanceof TrainerCard
                && ((TrainerCard) card).isSupport();

        hand.removeCard(card);
        boolean activated = cardWithEffect.activateEffect(game, this, target);
        if (!activated) {
            hand.addCard(card);
            throw new InvalidActionException(card.getName() + " no tuvo efecto en este momento.");
        }
        discardCard(card);
        if (isSupportCard) {
            hasPlayedTrainer = true;
        }
    }

    public boolean hasPlayedTrainer() {
        return hasPlayedTrainer;
    }

    // Revisa si la carta se puede jugar
    public void validatePlayCard(AbstractCard card) throws InvalidActionException {
        if (!(card instanceof Activable) || hand == null || !hand.getCards().contains(card)) {
            throw new InvalidActionException("Esa carta no se puede jugar.");
        }
        boolean isSupportCard = card instanceof TrainerCard && ((TrainerCard) card).isSupport();
        if (isSupportCard && hasPlayedTrainer) {
            throw new InvalidActionException("Solo puedes jugar una carta de soporte por turno.");
        }
    }

    public boolean useProfessorResearch() {
        if (hand == null) {
            return false;
        }
        for (AbstractCard discarded : hand.discardAll()) {
            discardCard(discarded);
        }
        drawCard();
        drawCard();
        return true;
    }

    public byte attachWaterEnergy(PokemonCard target, byte maximum) {
        if (target == null || maximum <= 0 || !isInPlay(target) || target.getType() != Type.WATER) {
            return (byte) 0;
        }
        target.setAttachedEnergy((byte) Math.min(
                Byte.MAX_VALUE, target.getAttachedEnergy() + maximum));
        return maximum;
    }

    public boolean healPokemon(PokemonCard pokemon, short amount) {
        if (amount <= 0 || !isInPlay(pokemon)
                || pokemon.getHealthPoints() >= pokemon.getMaxHealthPoints()) {
            return false;
        }
        pokemon.heal(amount);
        return true;
    }

    public boolean searchBasicPokemonInDeck() {
        if (deck == null || hand == null) {
            return false;
        }
        PokemonCard pokemon = deck.drawBasicPokemon();
        if (pokemon == null) {
            return false;
        }
        hand.addCard(pokemon);
        return true;
    }

    public boolean reduceActiveRetreatCost() {
        if (activePokemon == null || activeRetreatCostReduced) {
            return false;
        }
        activeRetreatCostReduced = true;
        return true;
    }

    public byte getActiveRetreatCost() {
        if (activePokemon == null) {
            return (byte) 0;
        }
        byte reduction = 0;
        if (activeRetreatCostReduced) {
            reduction = 1;
        }
        return (byte) Math.max(0, activePokemon.getRetreatCost() - reduction);
    }

    private boolean isInPlay(PokemonCard pokemon) {
        return pokemon != null
                && (pokemon == activePokemon || (bank != null && bank.contains(pokemon)));
    }

    private void awardPrizePoints(byte points) {
        int updatedPoints = prizePoints + points;
        if (updatedPoints > Byte.MAX_VALUE) {
            updatedPoints = Byte.MAX_VALUE;
        }
        prizePoints = (byte) updatedPoints;
    }

    private boolean isValidEvolved(PokemonCard evolution) {
        return evolution != null
                && !evolution.isBasicPokemon()
                && hand != null
                && hand.getCards().contains(evolution);
    }

    private PokemonCard findEligiblePokemonToEvolve(PokemonCard evolution) {
        if (activePokemon != null && canEvolve(activePokemon, evolution)) {
            return activePokemon;
        }

        if (bank != null) {
            for (PokemonCard pokemon : bank) {
                if (canEvolve(pokemon, evolution)) {
                    return pokemon;
                }
            }
        }
        return null;
    }

    private void executeEvolution(PokemonCard target, PokemonCard evolution) {
        evolution.setAttachedEnergy(target.getAttachedEnergy());

        short damageTaken = (short) (target.getMaxHealthPoints() - target.getHealthPoints());
        evolution.receiveDamage(damageTaken);

        if (target == activePokemon) {
            activePokemon = evolution;
        } else {
            int index = bank.indexOf(target);
            bank.set(index, evolution);
        }

        hand.removeCard(evolution);
        pokemonEligibleToEvolve.remove(target);
    }

    // Revisa si se puede evolucionar ese Pokémon
    public void validateEvolve(PokemonCard evolution, PokemonCard target) throws InvalidActionException {
        if (!isValidEvolved(evolution)) {
            throw new InvalidActionException("Esa carta no es una evolución de tu mano.");
        }
        if (!isInPlay(target)) {
            throw new InvalidActionException("Elige uno de tus Pokémon en juego.");
        }
        if (turnsStarted <= 1) {
            throw new InvalidActionException("No puedes evolucionar en tu primer turno.");
        }
        if (!evolution.canEvolveFrom(target)) {
            throw new InvalidActionException(evolution.getName() + " no evoluciona de " + target.getName() + ".");
        }
        if (!pokemonEligibleToEvolve.contains(target)) {
            throw new InvalidActionException(target.getName()
                    + " entró en juego este turno o ya evolucionó en este turno.");
        }
    }

    // Evoluciona el Pokémon elegido en el tablero
    public void evolvePokemon(PokemonCard evolution, PokemonCard target) throws InvalidActionException {
        validateEvolve(evolution, target);
        executeEvolution(target, evolution);
    }

    public boolean evolvePokemon(PokemonCard evolution) {
        if (!isValidEvolved(evolution)) {
            return false;
        }

        PokemonCard targetPokemon = findEligiblePokemonToEvolve(evolution);
        if (targetPokemon == null) {
            return false;
        }

        executeEvolution(targetPokemon, evolution);
        return true;
    }

    private boolean canEvolve(PokemonCard currentPokemon, PokemonCard evolution) {
        return currentPokemon != null
            && pokemonEligibleToEvolve.contains(currentPokemon)
            && evolution != null
            && evolution.canEvolveFrom(currentPokemon);    
    }
}
