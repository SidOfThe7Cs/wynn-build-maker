package sidly.build_maker.manual_item_searching;

import sidly.build_maker.WynnItem;
import sidly.build_maker.build.Pair;
import sidly.build_maker.build.SkillPoints;
import sidly.build_maker.crafteds.Crafter;
import sidly.build_maker.crafteds.MetaPlacementResult;
import sidly.build_maker.crafteds.Recipe;
import sidly.build_maker.enums.CraftableType;
import sidly.build_maker.enums.CraftingStation;
import sidly.build_maker.enums.Identification;

import java.util.*;

public class Ingredients {
    public enum FlippingResult {
        POSITIVE,
        ABSOLUTE_VALUE,
        NEGATIVE
    }

    public static List<WynnItem> getIngs(List<Identification> ids, List<Double> valueMultipliers, SkillPoints maxReqs, int extra, CraftingStation type) {
        Map<WynnItem, Double> temp = new HashMap<>();

        Set<WynnItem> options = Crafter.allNormalIngredientsByType.get(type);
        for (WynnItem ing : options) {
            if (ing.identifications == null) continue;
            boolean valid = true;
            SkillPoints remaining = SkillPoints.subtract(maxReqs, ing.itemOnlyIDs.getAsSp());
            if (remaining.strength + extra < 0) valid = false;
            if (remaining.dexterity + extra < 0) valid = false;
            if (remaining.intelligence + extra < 0) valid = false;
            if (remaining.defence + extra < 0) valid = false;
            if (remaining.agility + extra < 0) valid = false;

            boolean hasAnId = false;
            double value = 0;
            for (int i = 0; i < ids.size(); i++) {
                Map<Identification, WynnItem.IdentificationData> ingIds = ing.identifications;
                if (ingIds != null && ingIds.get(ids.get(i)) != null && ingIds.get(ids.get(i)).getIdPercent(100) > 0) {
                    hasAnId = true;
                    value += ing.identifications.get(ids.get(i)).getAverage() * valueMultipliers.get(i);
                }
            }
            if (valid && hasAnId) {
                temp.put(ing, value);
            }
        }

        return temp.entrySet().stream()
                .sorted(Map.Entry.<WynnItem, Double>comparingByValue().reversed())
                .map(Map.Entry::getKey)
                .toList();
    }


    public static Set<WynnItem> getMetaIngs(CraftingStation type) {
        return Crafter.allMetaIngredientsByType.get(type);
    }

    public static String getMetaIngRecipesSummary(Map<CraftingStation, List<MetaPlacementResult>> options) {
        StringBuilder sb = new StringBuilder();

        for (CraftingStation station : CraftingStation.values()) {
            sb.append("**").append(station).append("**\n");

            List<MetaPlacementResult> combos = options.getOrDefault(station, List.of());

            // Sort descending by total effectiveness
            List<MetaPlacementResult> sorted = combos.stream()
                    .sorted(Comparator.comparingDouble(MetaPlacementResult::getValue).reversed())
                    .toList();

            sorted.forEach(sb::append);

            //sb.append("\n**").append(station).append(" (for flipping)**\n");
            //sorted.stream().skip(Math.max(0, sorted.size() - 4)).forEach(sb::append);

            sb.append("\n"); // separate each enum by a blank line
        }

        return sb.toString();
    }

    public static Map<CraftingStation, List<MetaPlacementResult>> findBestFlipping(
            CraftableType itemType,
            int limit,
            FlippingResult flippingResult,
            boolean duraItem,
            int remainingDuraPerSlot,
            int finalDura) {
        Map<CraftingStation, List<MetaPlacementResult>> sortedResults = new HashMap<>();

        List<WynnItem> metaIngredients = new ArrayList<>(Crafter.allMetaIngredientsByType.get(itemType.getStation()));
        int totalSlots = 6;
        int maxToPlace = duraItem ? 4 : 5;

        // Min-heap storing worst at top so we can drop it when size > limit
        PriorityQueue<Pair<Recipe, Double>> bestQueue = new PriorityQueue<>(Comparator.comparingDouble(Pair::second));

        for (int numToPlace = 0; numToPlace <= maxToPlace; numToPlace++) {
            List<int[]> positionCombos = generateCombinations(totalSlots, numToPlace, false);
            List<int[]> ingredientChoices = generateCombinations(metaIngredients.size(), numToPlace, true);

            for (int[] positions : positionCombos) {
                for (int[] choice : ingredientChoices) {
                    WynnItem[] grid = new WynnItem[totalSlots];
                    Arrays.fill(grid, null);

                    for (int i = 0; i < numToPlace; i++) {
                        grid[positions[i]] = metaIngredients.get(choice[i]);
                    }

                    // insert dura item (very inefficiently)
                    if (duraItem) {
                        Set<WynnItem> normalItems = Crafter.allNormalIngredientsByType.get(itemType.getStation());
                        WynnItem highestDurabilityItem = normalItems.stream()
                                .max(Comparator.comparingInt(item -> item.itemOnlyIDs.durabilityModifier))
                                .orElse(null);

                        Recipe tempRecipe = new Recipe(grid, itemType, 3, 105);
                        Double[] tempMultipliers = tempRecipe.getMultipliers();
                        for (int i = 0; i < tempMultipliers.length; i++) {
                            switch (flippingResult) {
                                case POSITIVE -> {}
                                case NEGATIVE -> tempMultipliers[i] *= -1;
                                case ABSOLUTE_VALUE -> tempMultipliers[i] = Math.abs(tempMultipliers[i]);
                            }
                        }

                        // Find the null slot with the lowest multiplier
                        int lowestIndex = -1;
                        double lowestValue = Double.MAX_VALUE;
                        for (int i = 0; i < grid.length; i++) {
                            if (grid[i] == null && tempMultipliers[i] < lowestValue) {
                                lowestValue = tempMultipliers[i];
                                lowestIndex = i;
                            }
                        }

                        // Insert the highestDurabilityItem into that slot
                        if (lowestIndex != -1) {
                            grid[lowestIndex] = highestDurabilityItem;
                        }
                    }

                    Recipe recipe = new Recipe(grid, itemType, 3, 105);
                    MetaPlacementResult metaPlacementResult = new MetaPlacementResult(recipe);
                    int emptySlots = (int) Arrays.stream(grid).filter(Objects::isNull).count();
                    int duraRemaining = metaPlacementResult.getCraftedResult().durability.second() - finalDura;
                    int duraPerSlot = duraRemaining / emptySlots;
                    if (duraPerSlot < remainingDuraPerSlot) continue;


                    Double[] multipliers = recipe.getMultipliers();
                    WynnItem[] ings = recipe.getIngredients();

                    // Collect multipliers of empty slots
                    List<Double> emptyMultipliers = new ArrayList<>();
                    for (int i = 0; i < ings.length; i++) {
                        if (ings[i] == null && multipliers[i] != null) {
                            emptyMultipliers.add(multipliers[i]);
                        }
                    }
                    if (emptyMultipliers.isEmpty()) continue;

                    // Transform multipliers based on flippingResult
                    List<Double> transformed = new ArrayList<>(emptyMultipliers.size());
                    for (double val : emptyMultipliers) {
                        switch (flippingResult) {
                            case POSITIVE -> transformed.add(val);
                            case NEGATIVE -> transformed.add(-val);
                            case ABSOLUTE_VALUE -> transformed.add(Math.abs(val));
                        }
                    }

                    // Compute adjusted sum
                    double adjustedSum = transformed.stream()
                            .mapToDouble(Double::doubleValue)
                            .sum();




                    // Maintain only top 'limit'
                    if (bestQueue.size() < limit) {
                        bestQueue.offer(new Pair<>(recipe, adjustedSum));
                    } else if (adjustedSum > bestQueue.peek().second()) {
                        bestQueue.poll();
                        bestQueue.offer(new Pair<>(recipe, adjustedSum));
                    }
                }
            }
        }

        // Convert best recipes into MetaPlacementResults
        List<MetaPlacementResult> topResults = bestQueue.stream()
                .sorted((a, b) -> Double.compare(b.second(), a.second()))
                .map(pair -> {
                    MetaPlacementResult result = new MetaPlacementResult(pair.first());
                    result.setValue(pair.second());
                    return result;
                })
                .toList();

        sortedResults.put(itemType.getStation(), topResults);

        return sortedResults;
    }


    public static List<int[]> generateCombinations(int n, int k, boolean allowDuplicates) {
        List<int[]> combinations = new ArrayList<>();
        if (k < 0) return combinations;
        if (!allowDuplicates && k > n) return combinations; // can't pick more unique elements than exist

        if (k == 0) {
            combinations.add(new int[0]);
            return combinations;
        }

        if (allowDuplicates) {
            generateCombinationsWithRepetitionRecursive(new int[k], 0, n, combinations);
        } else {
            generateCombinationsRecursive(0, n, k, new int[k], 0, combinations);
        }

        return combinations;
    }

    // unique only
    private static void generateCombinationsRecursive(int startIndex, int n, int k, int[] currentCombination, int depth, List<int[]> out) {
        if (depth == k) {
            out.add(Arrays.copyOf(currentCombination, k));
            return;
        }

        // prune: last start is n - (k - depth)
        for (int i = startIndex; i <= n - (k - depth); i++) {
            currentCombination[depth] = i;
            generateCombinationsRecursive(i + 1, n, k, currentCombination, depth + 1, out);
        }
    }

    // allow duplicates
    private static void generateCombinationsWithRepetitionRecursive(int[] current, int depth, int n, List<int[]> out) {
        if (depth == current.length) {
            out.add(Arrays.copyOf(current, current.length));
            return;
        }

        for (int i = 0; i < n; i++) {
            current[depth] = i;
            generateCombinationsWithRepetitionRecursive(current, depth + 1, n, out);
        }
    }

}
