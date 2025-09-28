package sidly.build_maker.crafteds;

import sidly.build_maker.WynnItem;
import sidly.build_maker.enums.CraftableType;

import java.util.*;

public class MetaPlacementResult {
    private final Recipe recipe;
    private final CraftedItem craftedResult;
    private final double totalEffectiveness;

    public double getTotalEffectiveness() {
        return totalEffectiveness;
    }

    public MetaPlacementResult(Recipe recipe) {
        this.recipe = recipe;
        this.craftedResult = Crafter.craftItem(recipe);
        this.totalEffectiveness = recipe.computeTotalMultiplierForEmptySlots();
    }

    public static List<MetaPlacementResult> findBestMetaPlacement(CraftableType itemType) {
        return findBestMetaPlacement(itemType, 3, 105);
    }
    //TODO we are going to want to generate and store these once for each station
    public static List<MetaPlacementResult> findBestMetaPlacement(CraftableType itemType, int materialTier, int level) {
        final int totalSlots = 6;
        List<MetaPlacementResult> results = new ArrayList<>();
        List<WynnItem> metaIngredients = Crafter.allMetaIngredientsByType.get(itemType.getStation()).stream().toList();

        int maxToPlace = Math.min(4, metaIngredients.size());
        // For each possible number of meta ingredients to place (including 0)
        for (int numToPlace = 0; numToPlace <= maxToPlace; numToPlace++) {

            // All ways to pick 'numToPlace' positions out of 6
            List<int[]> positionCombos = generateCombinations(totalSlots, numToPlace);

            // All subsets (by index) of metaIngredients of size numToPlace
            List<int[]> metaIndexSubsets = generateCombinations(metaIngredients.size(), numToPlace);

            // Iterate every subset of meta ingredients we might place
            for (int[] metaSubset : metaIndexSubsets) {
                // Build the actual selected meta list
                List<WynnItem> selectedMeta = new ArrayList<>(numToPlace);
                for (int idx : metaSubset) selectedMeta.add(metaIngredients.get(idx));

                // All permutations of this selected-meta list (order matters because multipliers are index-dependent)
                List<List<WynnItem>> perms = generatePermutations(selectedMeta);

                // For each choice of positions and each permutation, evaluate the placement
                for (int[] positions : positionCombos) {
                    for (List<WynnItem> perm : perms) {

                        // Build grid and place metas according to permutation -> positions
                        WynnItem[] grid = new WynnItem[totalSlots];
                        Arrays.fill(grid, null);
                        for (int i = 0; i < perm.size(); i++) {
                            grid[positions[i]] = perm.get(i);
                        }

                        Recipe recipe = new Recipe(grid, itemType, materialTier, level);
                        results.add(new MetaPlacementResult(recipe));
                    }
                }
            }
        }

        return results.stream()
                .distinct() // removes duplicates using .equals() and .hashCode()
                .sorted(Comparator.comparingDouble(MetaPlacementResult::getTotalEffectiveness).reversed())
                .toList();
    }


    /**
     * Generate all combinations of k indices chosen from 0..(n-1).
     * Each combination is returned as an int[k] containing the selected indices (sorted ascending).
     * Returns an empty list if k < 0 or k > n. If k == 0 returns a single empty int[].
     */
    public static List<int[]> generateCombinations(int n, int k) {
        List<int[]> combinations = new ArrayList<>();
        if (k < 0 || k > n) return combinations;
        if (k == 0) {
            combinations.add(new int[0]);
            return combinations;
        }
        generateCombinationsRecursive(0, n, k, new int[k], 0, combinations);
        return combinations;
    }

    // Recursive helper: startIndex = next index to consider, depth = how many chosen so far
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

    /**
     * Generate all permutations of the given list.
     * The input list is NOT modified (we work on a local copy). Returned permutations are new lists.
     * If input is empty, returns a list containing a single empty list.
     */
    public static <T> List<List<T>> generatePermutations(List<T> items) {
        List<List<T>> permutations = new ArrayList<>();
        if (items == null) return permutations;
        if (items.isEmpty()) {
            permutations.add(new ArrayList<>());
            return permutations;
        }
        // use a working copy so we can swap in-place
        List<T> buffer = new ArrayList<>(items);
        permuteRecursive(buffer, 0, permutations);
        return permutations;
    }

    // permute buffer in place from index; restore after recursive call
    private static <T> void permuteRecursive(List<T> buffer, int index, List<List<T>> out) {
        if (index == buffer.size()) {
            out.add(new ArrayList<>(buffer)); // capture one permutation
            return;
        }
        for (int i = index; i < buffer.size(); i++) {
            Collections.swap(buffer, index, i);
            permuteRecursive(buffer, index + 1, out);
            Collections.swap(buffer, index, i); // restore
        }
    }

    @Override
    public String toString() {
        return "\n" + recipe.toIngredientString() + " multiplier: " + totalEffectiveness + "\n" + craftedResult.toStringShortened();
    }

    @Override
    public boolean equals(Object obj) {
        if (obj instanceof MetaPlacementResult other) {
            return this.totalEffectiveness == other.totalEffectiveness &&
                    Objects.equals(this.craftedResult, other.craftedResult);
        } else return false;
    }

    @Override
    public int hashCode() {
        return Objects.hash(
                totalEffectiveness,
                craftedResult
        );
    }

}