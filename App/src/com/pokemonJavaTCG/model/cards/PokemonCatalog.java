package com.pokemonJavaTCG.model.cards;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

public final class PokemonCatalog {

    private static final Map<String, Supplier<PokemonCard>> CARD_FACTORIES = new HashMap<>();

    static {
        CARD_FACTORIES.put("Pikachu", PokemonCatalog::createPikachu);
        CARD_FACTORIES.put("Raichu", PokemonCatalog::createRaichu);
        CARD_FACTORIES.put("Charmander", PokemonCatalog::createCharmander);
        CARD_FACTORIES.put("Charmeleon", PokemonCatalog::createCharmeleon);
        CARD_FACTORIES.put("Charizard", PokemonCatalog::createCharizard);
        CARD_FACTORIES.put("Squirtle", PokemonCatalog::createSquirtle);
        CARD_FACTORIES.put("Wartortle", PokemonCatalog::createWartortle);
        CARD_FACTORIES.put("Blastoise", PokemonCatalog::createBlastoise);
        CARD_FACTORIES.put("Jigglypuff", PokemonCatalog::createJigglypuff);
        CARD_FACTORIES.put("Wigglytuff", PokemonCatalog::createWigglytuff);
        CARD_FACTORIES.put("Magikarp", PokemonCatalog::createMagikarp);
        CARD_FACTORIES.put("Gyarados", PokemonCatalog::createGyarados);
        CARD_FACTORIES.put("Snorlax", PokemonCatalog::createSnorlax);
        CARD_FACTORIES.put("Mewtwo ex", PokemonCatalog::createMewtwoEx);
        CARD_FACTORIES.put("Zapdos ex", PokemonCatalog::createZapdosEx);
        CARD_FACTORIES.put("Moltres ex", PokemonCatalog::createMoltresEx);
        CARD_FACTORIES.put("Articuno ex", PokemonCatalog::createArticunoEx);
        CARD_FACTORIES.put("Growlithe", PokemonCatalog::createGrowlithe);
        CARD_FACTORIES.put("Arcanine", PokemonCatalog::createArcanine);
        CARD_FACTORIES.put("Psyduck", PokemonCatalog::createPsyduck);
        CARD_FACTORIES.put("Golduck", PokemonCatalog::createGolduck);
        CARD_FACTORIES.put("Electabuzz", PokemonCatalog::createElectabuzz);
        CARD_FACTORIES.put("Gastly", PokemonCatalog::createGastly);
        CARD_FACTORIES.put("Haunter", PokemonCatalog::createHaunter);
        CARD_FACTORIES.put("Gengar", PokemonCatalog::createGengar);
    }

    private PokemonCatalog() {
    }

    public static AbstractCard createCardByName(String cardName) {
        if (cardName == null) {
            return null;
        }
        Supplier<PokemonCard> factory = CARD_FACTORIES.get(cardName);
        if (factory == null) {
            return null;
        }
        return factory.get();
    }

    public static PokemonCard createPikachu() {
        ArrayList<Attack> attacks = new ArrayList<>();
        attacks.add(createAttack("Mordisco", Type.ELECTRIC, 1, 20));
        return withType(createBasicPokemon("Pikachu", 60, 1, attacks, false), Type.ELECTRIC);
    }

    public static PokemonCard createCharmander() {
        ArrayList<Attack> attacks = new ArrayList<>();
        attacks.add(createAttack("Ascuas", Type.FIRE, 1, 30));
        return withType(createBasicPokemon("Charmander", 60, 1, attacks, false), Type.FIRE);
    }

    public static PokemonCard createSquirtle() {
        ArrayList<Attack> attacks = new ArrayList<>();
        attacks.add(createAttack("Placaje", Type.WATER, 1, 20));
        return withType(createBasicPokemon("Squirtle", 60, 1, attacks, false), Type.WATER);
    }

    public static PokemonCard createJigglypuff() {
        ArrayList<Attack> attacks = new ArrayList<>();
        attacks.add(createAttack("Golpe", Type.COLORLESS, 1, 20));
        return withType(createBasicPokemon("Jigglypuff", 70, 1, attacks, false), Type.COLORLESS);
    }

    public static PokemonCard createMagikarp() {
        ArrayList<Attack> attacks = new ArrayList<>();
        attacks.add(createAttack("Chapoteo", Type.WATER, 1, 10));
        return withType(createBasicPokemon("Magikarp", 30, 1, attacks, false), Type.WATER);
    }

    public static PokemonCard createSnorlax() {
        ArrayList<Attack> attacks = new ArrayList<>();
        attacks.add(createAttack("Golpe Cuerpo", Type.COLORLESS, 3, 100));
        return withType(createBasicPokemon("Snorlax", 150, 3, attacks, false), Type.COLORLESS);
    }

    public static PokemonCard createMewtwoEx() {
        ArrayList<Attack> attacks = new ArrayList<>();
        attacks.add(createAttack("Ataque Psiquico", Type.PSYCHIC, 2, 50));
        attacks.add(createAttack("Psicorrayo", Type.PSYCHIC, 3, 150));
        return withType(createBasicPokemon("Mewtwo ex", 150, 2, attacks, true), Type.PSYCHIC);
    }

    public static PokemonCard createZapdosEx() {
        ArrayList<Attack> attacks = new ArrayList<>();
        attacks.add(createAttack("Picotazo", Type.COLORLESS, 1, 30));
        attacks.add(createAttack("Tormenta Electrica", Type.ELECTRIC, 3, 100));
        return withType(createBasicPokemon("Zapdos ex", 130, 2, attacks, true), Type.ELECTRIC);
    }

    public static PokemonCard createMoltresEx() {
        ArrayList<Attack> attacks = new ArrayList<>();
        attacks.add(createAttack("Aleteo", Type.COLORLESS, 1, 30));
        attacks.add(createAttack("Danza Infernal", Type.FIRE, 3, 70));
        return withType(createBasicPokemon("Moltres ex", 130, 2, attacks, true), Type.FIRE);
    }

    public static PokemonCard createArticunoEx() {
        ArrayList<Attack> attacks = new ArrayList<>();
        attacks.add(createAttack("Viento Helado", Type.WATER, 1, 30));
        attacks.add(createAttack("Ventisca", Type.WATER, 3, 100));
        return withType(createBasicPokemon("Articuno ex", 130, 2, attacks, true), Type.WATER);
    }

    public static PokemonCard createRaichu() {
        ArrayList<Attack> attacks = new ArrayList<>();
        attacks.add(createAttack("Trueno", Type.ELECTRIC, 2, 60));
        return withType(createStageOnePokemon("Raichu", 100, 1, attacks, false, "Pikachu"), Type.ELECTRIC);
    }

    public static PokemonCard createCharmeleon() {
        ArrayList<Attack> attacks = new ArrayList<>();
        attacks.add(createAttack("Garra ígnea", Type.FIRE, 2, 50));
        return withType(createStageOnePokemon("Charmeleon", 90, 2, attacks, false, "Charmander"), Type.FIRE);
    }

    public static PokemonCard createCharizard() {
        ArrayList<Attack> attacks = new ArrayList<>();
        attacks.add(createAttack("Giro Fuego", Type.FIRE, 4, 120));
        return withType(createStageTwoPokemon("Charizard", 150, 2, attacks, false, "Charmeleon"), Type.FIRE);
    }

    public static PokemonCard createWartortle() {
        ArrayList<Attack> attacks = new ArrayList<>();
        attacks.add(createAttack("Salpicadura", Type.WATER, 2, 40));
        return withType(createStageOnePokemon("Wartortle", 80, 1, attacks, false, "Squirtle"), Type.WATER);
    }

    public static PokemonCard createBlastoise() {
        ArrayList<Attack> attacks = new ArrayList<>();
        attacks.add(createAttack("Hidrobomba", Type.WATER, 3, 100));
        return withType(createStageTwoPokemon("Blastoise", 150, 3, attacks, false, "Wartortle"), Type.WATER);
    }

    public static PokemonCard createWigglytuff() {
        ArrayList<Attack> attacks = new ArrayList<>();
        attacks.add(createAttack("Bofetón", Type.COLORLESS, 2, 50));
        return withType(createStageOnePokemon("Wigglytuff", 110, 2, attacks, false, "Jigglypuff"), Type.COLORLESS);
    }

    public static PokemonCard createGyarados() {
        ArrayList<Attack> attacks = new ArrayList<>();
        attacks.add(createAttack("Hiperrayo", Type.WATER, 4, 100));
        return withType(createStageOnePokemon("Gyarados", 150, 4, attacks, false, "Magikarp"), Type.WATER);
    }
    public static PokemonCard createGrowlithe() {
        ArrayList<Attack> attacks = new ArrayList<>();
        attacks.add(createAttack("Mordisco", Type.COLORLESS, 1, 10));
        return withType(createBasicPokemon("Growlithe", 70, 1, attacks, false), Type.FIRE);
    }

    public static PokemonCard createArcanine() {
        ArrayList<Attack> attacks = new ArrayList<>();
        attacks.add(createAttack("Lanzallamas", Type.FIRE, 3, 90));
        // Fase 2 (1 evolución), evoluciona de Growlithe
        return withType(createStageOnePokemon("Arcanine", 130, 2, attacks, false, "Growlithe"), Type.FIRE);
    }

    // ---------- TIPO AGUA ----------
    public static PokemonCard createPsyduck() {
        ArrayList<Attack> attacks = new ArrayList<>();
        attacks.add(createAttack("Dolor de Cabeza", Type.WATER, 1, 20));
        return withType(createBasicPokemon("Psyduck", 60, 1, attacks, false), Type.WATER);
    }

    public static PokemonCard createGolduck() {
        ArrayList<Attack> attacks = new ArrayList<>();
        attacks.add(createAttack("Rayo Aurora", Type.WATER, 2, 60));
        return withType(createStageOnePokemon("Golduck", 90, 1, attacks, false, "Psyduck"), Type.WATER);
    }

    // ---------- TIPO ELÉCTRICO ----------
    public static PokemonCard createElectabuzz() {
        ArrayList<Attack> attacks = new ArrayList<>();
        attacks.add(createAttack("Puño Trueno", Type.ELECTRIC, 2, 40));
        return withType(createBasicPokemon("Electabuzz", 80, 1, attacks, false), Type.ELECTRIC);
    }

    // ---------- TIPO PSÍQUICO ----------
    public static PokemonCard createGastly() {
        ArrayList<Attack> attacks = new ArrayList<>();
        attacks.add(createAttack("Lengüetazo", Type.PSYCHIC, 1, 10));
        return withType(createBasicPokemon("Gastly", 50, 1, attacks, false), Type.PSYCHIC);
    }

    public static PokemonCard createHaunter() {
        ArrayList<Attack> attacks = new ArrayList<>();
        attacks.add(createAttack("Tinieblas", Type.PSYCHIC, 2, 40));
        return withType(createStageOnePokemon("Haunter", 70, 1, attacks, false, "Gastly"), Type.PSYCHIC);
    }

    public static PokemonCard createGengar() {
        ArrayList<Attack> attacks = new ArrayList<>();
        attacks.add(createAttack("Bola Sombra", Type.PSYCHIC, 3, 80));
        return withType(createStageTwoPokemon("Gengar", 130, 2, attacks, false, "Haunter"), Type.PSYCHIC);
    }

    private static Attack createAttack(String name, Type type, int energyCost, int baseDamage) {
        if (energyCost < 0 || energyCost > Byte.MAX_VALUE
                || baseDamage < 0 || baseDamage > Short.MAX_VALUE) {
            throw new IllegalArgumentException("El costo o el dano del ataque esta fuera de rango.");
        }
        return new Attack(name, type, (byte) energyCost, (short) baseDamage);
    }

    private static void validatePokemonAttributes(int healthPoints, int retreatCost) {
    if (healthPoints < 0 || healthPoints > Short.MAX_VALUE
            || retreatCost < 0 || retreatCost > Byte.MAX_VALUE) {
        throw new IllegalArgumentException("Los atributos numericos del Pokemon estan fuera de rango.");
    }
}
    private static PokemonCard createBasicPokemon(String name, int healthPoints, int retreatCost,
            ArrayList<Attack> attacks, boolean isEx) {
         validatePokemonAttributes(healthPoints, retreatCost);
    return new BasicPokemonCard(name, (short) healthPoints, (byte) retreatCost, attacks, isEx);
}

private static PokemonCard createStageOnePokemon(String name, int healthPoints, int retreatCost,
        ArrayList<Attack> attacks, boolean isEx, String evolvesFrom) {
    validatePokemonAttributes(healthPoints, retreatCost);
    return new StageOnePokemonCard(name, (short) healthPoints, (byte) retreatCost,
            attacks, isEx, evolvesFrom);
}

private static PokemonCard createStageTwoPokemon(String name, int healthPoints, int retreatCost,
        ArrayList<Attack> attacks, boolean isEx, String evolvesFrom) {
    validatePokemonAttributes(healthPoints, retreatCost);
    return new StageTwoPokemonCard(name, (short) healthPoints, (byte) retreatCost,
            attacks, isEx, evolvesFrom);
}
    private static PokemonCard withType(PokemonCard pokemon, Type type) {
        pokemon.setType(type);
        return pokemon;
    }

    public static ArrayList<PokemonCard> createAllPokemonCards() {
        ArrayList<PokemonCard> cards = new ArrayList<>();
        cards.add(createPikachu());
        cards.add(createRaichu());
        cards.add(createCharmander());
        cards.add(createCharmeleon());
        cards.add(createCharizard());
        cards.add(createSquirtle());
        cards.add(createWartortle());
        cards.add(createBlastoise());
        cards.add(createJigglypuff());
        cards.add(createWigglytuff());
        cards.add(createMagikarp());
        cards.add(createGyarados());
        cards.add(createSnorlax());
        cards.add(createMewtwoEx());
        cards.add(createZapdosEx());
        cards.add(createMoltresEx());
        cards.add(createArticunoEx());
        cards.add(createGrowlithe());
        cards.add(createArcanine());
        cards.add(createPsyduck());
        cards.add(createGolduck());
        cards.add(createElectabuzz());
        cards.add(createGastly());
        cards.add(createHaunter());
        cards.add(createGengar());
        return cards;
    }

    // ---------- Lineas de evolucion ----------

    public static ArrayList<PokemonCard> createPikachuEvolutionLine() {
        ArrayList<PokemonCard> evolutionLine = new ArrayList<>();
        evolutionLine.add(createPikachu());
        evolutionLine.add(createRaichu());
        return evolutionLine;
    }

    public static ArrayList<PokemonCard> createCharmanderEvolutionLine() {
        ArrayList<PokemonCard> evolutionLine = new ArrayList<>();
        evolutionLine.add(createCharmander());
        evolutionLine.add(createCharmeleon());
        evolutionLine.add(createCharizard());
        return evolutionLine;
    }

    public static ArrayList<PokemonCard> createSquirtleEvolutionLine() {
        ArrayList<PokemonCard> evolutionLine = new ArrayList<>();
        evolutionLine.add(createSquirtle());
        evolutionLine.add(createWartortle());
        evolutionLine.add(createBlastoise());
        return evolutionLine;
    }

    public static ArrayList<PokemonCard> createJigglypuffEvolutionLine() {
        ArrayList<PokemonCard> evolutionLine = new ArrayList<>();
        evolutionLine.add(createJigglypuff());
        evolutionLine.add(createWigglytuff());
        return evolutionLine;
    }

    public static ArrayList<PokemonCard> createMagikarpEvolutionLine() {
        ArrayList<PokemonCard> evolutionLine = new ArrayList<>();
        evolutionLine.add(createMagikarp());
        evolutionLine.add(createGyarados());
        return evolutionLine;
    }
    public static ArrayList<PokemonCard> createGrowlitheEvolutionLine() {
        ArrayList<PokemonCard> evolutionLine = new ArrayList<>();
        evolutionLine.add(createGrowlithe());
        evolutionLine.add(createArcanine());
        return evolutionLine;
    }

    public static ArrayList<PokemonCard> createPsyduckEvolutionLine() {
        ArrayList<PokemonCard> evolutionLine = new ArrayList<>();
        evolutionLine.add(createPsyduck());
        evolutionLine.add(createGolduck());
        return evolutionLine;
    }

    public static ArrayList<PokemonCard> createGastlyEvolutionLine() {
        ArrayList<PokemonCard> evolutionLine = new ArrayList<>();
        evolutionLine.add(createGastly());
        evolutionLine.add(createHaunter());
        evolutionLine.add(createGengar());
        return evolutionLine;
    }
}
