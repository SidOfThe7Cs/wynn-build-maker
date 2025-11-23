package sidly.build_maker.crafteds;

import java.util.*;

public class MetaPlacementResult {
    private final Recipe recipe;
    private final CraftedItem craftedResult;
    private double value;

    public double getValue() {
        return value;
    }

    public void setValue(double value) {
        this.value = value;
    }

    public Recipe getRecipe() {
        return recipe;
    }

    public CraftedItem getCraftedResult() {
        return craftedResult;
    }

    public MetaPlacementResult(Recipe recipe) {
        this.recipe = recipe;
        this.craftedResult = Crafter.craftItem(recipe);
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
        return "\n" + recipe.toIngredientString() + " multiplier: " + value + "\n" + craftedResult.toStringShortened();
    }

    @Override
    public boolean equals(Object obj) {
        if (obj instanceof MetaPlacementResult other) {
            return this.value == other.value &&
                    Objects.equals(this.craftedResult, other.craftedResult);
        } else return false;
    }

    @Override
    public int hashCode() {
        return Objects.hash(
                value,
                craftedResult
        );
    }

}