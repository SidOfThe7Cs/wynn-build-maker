package sidly.build_maker.crafteds;

import sidly.build_maker.WynnItem;
import sidly.build_maker.build.BuildInfo;
import sidly.build_maker.build.Pair;
import sidly.build_maker.enums.Craftable;
import sidly.build_maker.enums.CraftingType;
import sidly.build_maker.enums.Identification;
import sidly.build_maker.enums.ItemType;
import sidly.build_maker.WynnItem.*;
import java.util.*;

public class Crafter {

    private static Map<CraftingType, Set<WynnItem>> allIngredientsByType = new HashMap<>();
    private static Map<String, WynnItem> allIngredients = new HashMap<>();

    public static WynnItem getIng(String name) {
        return allIngredients.get(name);
    }

    public static void updateDatabase(Map<String, WynnItem> itemDatabase) {
        for (Map.Entry<String, WynnItem> entry : itemDatabase.entrySet()) {
            WynnItem item = entry.getValue();
            if (item.type != ItemType.INGREDIENT) continue;

            allIngredients.put(entry.getKey(), entry.getValue());
            if (item.requirements.skills != null) {
                for (CraftingType type : item.requirements.skills) {
                    allIngredientsByType
                            .computeIfAbsent(type, k -> new HashSet<>())
                            .add(item);
                }
            } else System.out.println("skills was null");
        }
    }
    public static void test(){
        //System.out.println(allIngredients.get(CraftingType.JEWELING).stream().filter(wynnItem -> wynnItem.ingredientPositionModifiers.hasAny()).toList());
        String[] ings = {"Decaying Heart", "Bob's Tear", "Negative Rafflesia", "Atmospheric Aspect", "Atmospheric Aspect", "Atmospheric Aspect"};
        craftItem(new Recipe(ings, CraftingType.TAILORING, Craftable.LEGGINGS, 3, 105));
    }

    private static CraftedItem craftItem(Recipe recipe) {

        CraftedItem crafted = new CraftedItem();
        Constants.RecipeRange recipeData = Constants.getByLevel(recipe.getLevel());
        if (recipeData == null) {
            System.err.println("failed to get recipe data");
            return crafted;
        }

        Map<Identification, IdentificationData> ids = new HashMap<>();

        ItemOnlyIDs itemOnlyIds = new ItemOnlyIDs();
        ConsumableOnlyIDs consumableOnlyIDs = new ConsumableOnlyIDs();

        Double[] metaMultipliers = recipe.getMultipliers();

        for (int i = 0; i < recipe.getIngredients().length; i++) {
            WynnItem ing = recipe.getIngredients()[i];
            if (ing == null) {
                System.out.println("could find ing named " + ing.name);
                return crafted;
            }
            if (!ing.requirements.skills.contains(recipe.getType())) {
                System.out.println("cannot use " + ing.name + " for " + recipe.getType());
                return crafted;
            }
            int levelReq = ing.requirements.level;
            if (levelReq > recipeData.level().second()) {
                System.out.println("cannot use ingredient " + ing.name + " for level range "
                        + recipeData.level().first() + "-" + recipeData.level().second()
                        + " requires level " + levelReq);
            }

            double multiplier = metaMultipliers[i];
            // add to running total of ids
            if (ing.identifications != null) {
                for (Map.Entry<Identification, IdentificationData> entry : ing.identifications.entrySet()) {
                    Identification id = entry.getKey();
                    IdentificationData idData = entry.getValue();

                    // apply multiplier from other meta-ingredients
                    IdentificationData scaled = idData.applyMetaIngMultiplier(multiplier);

                    ids.merge(id, scaled, (existing, incoming) -> existing.add(incoming));
                }
            }


            consumableOnlyIDs = consumableOnlyIDs.add(ing.consumableOnlyIDs);
            itemOnlyIds = itemOnlyIds.add(ing.itemOnlyIDs.applyMetaIngMultiplier(multiplier));

        }

        crafted.levelRange = recipeData.level();
        crafted.recipe = recipe;
        crafted.allowCraftsman = true;
        crafted.itemOnlyIDs = itemOnlyIds;
        crafted.consumableOnlyIDs = consumableOnlyIDs;
        crafted.requirements = new Requirements(itemOnlyIds);
        crafted.identifications = ids;
        crafted.durability = getDurability(recipe.getMaterialTier(), recipeData, itemOnlyIds);
        Pair<Integer, Integer> health = recipeData.health().multiply(Constants.getMaterialMultiplier(recipe.getMaterialTier()));
        crafted.baseHealth = health.multiply(3.0/4.0).roundToInt(); // i have no idea why

        System.out.println(crafted.getPrintable());

        return crafted;
    }

    private static Pair<Integer, Integer> getDurability(int materialTier, Constants.RecipeRange recipeData, ItemOnlyIDs itemOnlyIds) {
        Pair<Integer, Integer> durabilityBase = recipeData.durability();
        int durabilityModifier = itemOnlyIds.durabilityModifier / 1000;
        durabilityBase = durabilityBase.multiply(Constants.getMaterialMultiplier(materialTier));
        return durabilityBase.add(durabilityModifier).roundToInt();
    }

    public List<CraftedItem> craftTopItems(BuildInfo bI, Craftable type) {
        List<CraftedItem> results = new ArrayList<>();

        int minDura = bI.getMinDura();

        return results;
    }


}
