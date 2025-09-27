package sidly.build_maker.crafteds;

import sidly.build_maker.WynnItem;
import sidly.build_maker.enums.Craftable;
import sidly.build_maker.enums.CraftingType;

import java.util.Arrays;

public class Recipe {
    private WynnItem[] ingredients;
    private CraftingType type;
    private Craftable itemType;
    private int materialTier;
    private int level;

    public Recipe(String[] ingredients, CraftingType type, Craftable itemType, int materialTier, int level) {
        if (ingredients.length != 6) {
            System.out.println("need 6 ingredients for a recipe");
            return;
        }

        this.ingredients = Arrays.stream(ingredients)
                .map(Crafter::getIng)
                .toArray(WynnItem[]::new);

        this.itemType = itemType;
        this.materialTier = materialTier;
        this.type = type;
        this.level = Math.clamp(level, 1, 103);
    }

    public WynnItem[] getIngredients() {
        return ingredients;
    }

    public CraftingType getType() {
        return type;
    }

    public Craftable getItemType() {
        return itemType;
    }

    public int getMaterialTier() {
        return materialTier;
    }

    public int getLevel() {
        return level;
    }

    public Double[] getMultipliers() {
        Double[] multipliers = new Double[6];
        Arrays.fill(multipliers, 1.0);

        for (int slot = 0; slot < ingredients.length; slot++) {
            Double[] modArray = ingredients[slot].ingredientPositionModifiers.getMultipliers(slot);
            for (int i = 0; i < multipliers.length; i++) {
                multipliers[i] += modArray[i];
            }
        }

        return multipliers;
    }

}
