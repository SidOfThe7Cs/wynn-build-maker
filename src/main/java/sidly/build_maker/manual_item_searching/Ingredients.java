package sidly.build_maker.manual_item_searching;

import sidly.build_maker.WynnItem;
import sidly.build_maker.build.SkillPoints;
import sidly.build_maker.crafteds.Crafter;
import sidly.build_maker.enums.CraftingStation;
import sidly.build_maker.enums.Identification;

import java.util.*;

public class Ingredients {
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
}
