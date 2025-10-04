package sidly.build_maker.manual_item_searching;

import sidly.build_maker.Main;
import sidly.build_maker.WynnItem;
import sidly.build_maker.build.SkillPoints;
import sidly.build_maker.enums.ItemType;
import sidly.build_maker.enums.StatType;

import java.util.Comparator;
import java.util.List;

public class Items {
    public static List<WynnItem> getHighestSp(List<StatType> statTypes, SkillPoints maxReqs, ItemType type, int extra) {
        return Main.itemsByType.get(type).stream()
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
