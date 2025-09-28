package sidly.build_maker.crafteds;

import sidly.build_maker.FormatUtils;
import sidly.build_maker.WynnItem;
import sidly.build_maker.enums.CraftableType;

import java.util.Arrays;

public class Recipe {
    private final WynnItem[] ingredients;
    private final CraftableType type;
    private final int materialTier;
    private final int level;
    private final Double[] multipliers;

    public Recipe(String[] ingredients, CraftableType itemType, int materialTier, int level) {
        this(
                Arrays.stream(ingredients)
                        .map(Crafter::getIng)
                        .toArray(WynnItem[]::new),
                itemType,
                materialTier,
                level
        );
    }
    public Recipe(WynnItem[] ingredients, CraftableType itemType, int materialTier, int level) {
        if (ingredients.length != 6) {
            throw new IllegalArgumentException("A recipe must have exactly 6 ingredients (2x3).");
        }

        this.ingredients = ingredients;
        this.type = itemType;
        this.materialTier = materialTier;
        this.level = Math.clamp(level, 1, 103);
        this.multipliers = initMultipliers();
    }


    public WynnItem[] getIngredients() {
        return ingredients;
    }

    public CraftableType getType() {
        return type;
    }

    public int getMaterialTier() {
        return materialTier;
    }

    public int getLevel() {
        return level;
    }

    public Double[] getMultipliers() {
        return multipliers;
    }

    public Double[] initMultipliers() {
        Double[] multipliers = new Double[6];
        Arrays.fill(multipliers, 1.0);

        for (int slot = 0; slot < ingredients.length; slot++) {
            if (ingredients[slot] == null) continue;
            Double[] modArray = ingredients[slot].ingredientPositionModifiers.getMultipliers(slot);
            for (int i = 0; i < multipliers.length; i++) {
                multipliers[i] += modArray[i];
            }
        }

        return multipliers;
    }

    public double computeTotalMultiplierForEmptySlots() {
        double total = 0;
        Double[] multipliers = getMultipliers();

        for (int i = 0; i < multipliers.length; i++) {
            if (this.ingredients[i] == null) total += multipliers[i];
        }

        return FormatUtils.ignoreFloatingPointErrors(total);
    }

    @Override
    public String toString() {
        return type.getStation() + " " + Arrays.toString(ingredients);
    }

    public String toIngredientString() {
        return Arrays.toString(ingredients);
    }

    @Override
    public boolean equals(Object obj) {
        if (obj instanceof Recipe other) {
            return Arrays.equals(this.ingredients, other.ingredients);
        }
        return false;
    }

    @Override
    public int hashCode() {
        return Arrays.hashCode(ingredients);
    }

}
