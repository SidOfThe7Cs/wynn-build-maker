package sidly.build_maker.crafteds;

import sidly.build_maker.WynnItem;
import sidly.build_maker.build.BuildInfo;
import sidly.build_maker.build.Pair;
import sidly.build_maker.enums.CraftableType;
import sidly.build_maker.enums.CraftingStation;
import sidly.build_maker.enums.Identification;
import sidly.build_maker.enums.ItemType;
import sidly.build_maker.WynnItem.*;
import java.util.*;

public class Crafter {

    private static final Map<CraftingStation, Set<WynnItem>> allIngredientsByType = new HashMap<>();
    private static final Map<String, WynnItem> allIngredients = new HashMap<>();
    private static final Map<CraftingStation, Set<WynnItem>> allNormalIngredientsByType = new HashMap<>();
    private static final Map<String, WynnItem> allNormalIngredients = new HashMap<>();
    public static final Map<CraftingStation, Set<WynnItem>> allMetaIngredientsByType = new HashMap<>();
    private static final Map<String, WynnItem> allMetaIngredients = new HashMap<>();
    public static Map<CraftingStation, List<MetaPlacementResult>> allMetaCombinations = new HashMap<>();

    public static WynnItem getIng(String name) {
        return allIngredients.get(name);
    }

    public static void updateDatabase(Map<String, WynnItem> itemDatabase) {
        for (Map.Entry<String, WynnItem> entry : itemDatabase.entrySet()) {
            WynnItem item = entry.getValue();
            if (item.type != ItemType.INGREDIENT) continue;

            boolean isMeta = item.ingredientPositionModifiers != null && item.ingredientPositionModifiers.hasAny();

            // Update the appropriate global maps
            if (isMeta) {
                allMetaIngredients.put(entry.getKey(), item);
            } else {
                allNormalIngredients.put(entry.getKey(), item);
            }

            if (item.requirements.skills != null) {
                for (CraftingStation type : item.requirements.skills) {
                    if (isMeta) {
                        allMetaIngredientsByType.computeIfAbsent(type, k -> new HashSet<>()).add(item);
                    } else {
                        allNormalIngredientsByType.computeIfAbsent(type, k -> new HashSet<>()).add(item);
                    }
                    // Update combined map for all ingredients by type
                    allIngredientsByType.computeIfAbsent(type, k -> new HashSet<>()).add(item);
                }
            } else {
                System.out.println("skills was null for " + entry.getKey());
            }

            // Update combined map for all ingredients
            allIngredients.put(entry.getKey(), item);
        }

        allMetaCombinations.put(CraftingStation.TAILORING, MetaPlacementResult.findBestMetaPlacement(CraftableType.LEGGINGS));
        allMetaCombinations.put(CraftingStation.WOODWORKING, MetaPlacementResult.findBestMetaPlacement(CraftableType.WANDS));
        allMetaCombinations.put(CraftingStation.ARMOURING, MetaPlacementResult.findBestMetaPlacement(CraftableType.HELMETS));
        allMetaCombinations.put(CraftingStation.SCRIBING, MetaPlacementResult.findBestMetaPlacement(CraftableType.SCROLLS));
        allMetaCombinations.put(CraftingStation.ALCHEMISM, MetaPlacementResult.findBestMetaPlacement(CraftableType.POTIONS));
        allMetaCombinations.put(CraftingStation.COOKING, MetaPlacementResult.findBestMetaPlacement(CraftableType.FOOD));
        allMetaCombinations.put(CraftingStation.JEWELING, MetaPlacementResult.findBestMetaPlacement(CraftableType.RINGS));
        allMetaCombinations.put(CraftingStation.WEAPONSMITHING, MetaPlacementResult.findBestMetaPlacement(CraftableType.SPEARS));
    }

    public static void test(){
        //System.out.println(allIngredients.get(CraftingType.JEWELING).stream().filter(wynnItem -> wynnItem.ingredientPositionModifiers.hasAny()).toList());
        String[] ings = {"Decaying Heart", "Bob's Tear", "Negative Rafflesia", "Atmospheric Aspect", "Atmospheric Aspect", "Atmospheric Aspect"};
        craftItem(new Recipe(ings, CraftableType.LEGGINGS, 3, 105));

        System.out.println(getMetaIngRecipesSummary());
    }

    public static CraftedItem craftItem(Recipe recipe) {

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
                continue;
            }
            if (!ing.requirements.skills.contains(recipe.getType().getStation())) {
                System.out.println("cannot use " + ing.name + " for " + recipe.getType().getStation());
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

        //System.out.println(crafted.getPrintable());

        return crafted;
    }

    private static Pair<Integer, Integer> getDurability(int materialTier, Constants.RecipeRange recipeData, ItemOnlyIDs itemOnlyIds) {
        Pair<Integer, Integer> durabilityBase = recipeData.durability();
        int durabilityModifier = itemOnlyIds.durabilityModifier / 1000;
        durabilityBase = durabilityBase.multiply(Constants.getMaterialMultiplier(materialTier));
        return durabilityBase.add(durabilityModifier).roundToInt();
    }

    public static List<CraftedItem> craftTopItems(BuildInfo bI, CraftableType type) {
        List<CraftedItem> results = new ArrayList<>();

        int minDura = bI.getMinDura();
        Set<WynnItem> normalIng = allNormalIngredientsByType.get(type.getStation());
        List<MetaPlacementResult> metaPlacementResults = allMetaCombinations.get(type.getStation());


        return results;
    }

    public static String getMetaIngRecipesSummary() {
        StringBuilder sb = new StringBuilder();

        for (CraftingStation station : CraftingStation.values()) {
            sb.append("**").append(station).append("**\n");

            List<MetaPlacementResult> combos = allMetaCombinations.getOrDefault(station, List.of());

            // Sort descending by total effectiveness
            List<MetaPlacementResult> sorted = combos.stream()
                    .sorted(Comparator.comparingDouble(MetaPlacementResult::getTotalEffectiveness).reversed())
                    .toList();

            sorted.stream().limit(10).forEach(sb::append);

            sb.append("\n**").append(station).append(" (for flipping)**\n");
            sorted.stream().skip(Math.max(0, sorted.size() - 4)).forEach(sb::append);

            sb.append("\n"); // separate each enum by a blank line
        }

        return sb.toString();
    }

}
