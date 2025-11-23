package sidly.build_maker.manual_item_searching;

import sidly.build_maker.Main;
import sidly.build_maker.WynnItem;
import sidly.build_maker.build.SkillPoints;
import sidly.build_maker.crafteds.Crafter;
import sidly.build_maker.enums.CraftableType;
import sidly.build_maker.enums.CraftingStation;
import sidly.build_maker.enums.StatType;
import sidly.build_maker.enums.sub_types.AccessoryType;
import sidly.build_maker.enums.sub_types.ArmourType;

import java.util.Comparator;
import java.util.List;
import java.util.Set;

public class Items {
    public static List<WynnItem> getHighestSp(List<StatType> statTypes, SkillPoints maxReqs, ArmourType armType, AccessoryType accType, int extra) {
        Set<WynnItem> allOptions;
        if (armType != null) allOptions = Main.armourBySubType.get(armType);
        else if (accType != null) allOptions = Main.accessoriesBySubType.get(accType);
        else return null;

        return allOptions.stream()
                // ✅ filter out items that exceed the maxReqs (plus extra)
                .filter(item -> {
                    SkillPoints remaining = SkillPoints.subtract(maxReqs, item.requirements.getSp());
                    return remaining.strength + extra >= 0 &&
                            remaining.dexterity + extra >= 0 &&
                            remaining.intelligence + extra >= 0 &&
                            remaining.defence + extra >= 0 &&
                            remaining.agility + extra >= 0;
                })
                // ✅ sort by sum of chosen stats
                .sorted(Comparator.comparingInt((WynnItem item) -> {
                    SkillPoints sp = item.getBonusSkillPoints(true);
                    return statTypes.stream().mapToInt(sp::get).sum();
                }).reversed())
                .toList();

    }
}
