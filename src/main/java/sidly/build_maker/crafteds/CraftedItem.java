package sidly.build_maker.crafteds;

import sidly.build_maker.WynnItem;
import sidly.build_maker.build.Pair;
import sidly.build_maker.build.SkillPoints;
import sidly.build_maker.enums.Identification;

import java.util.List;
import java.util.Map;

public class CraftedItem extends WynnItem {
    Pair<Integer, Integer> baseHealth;
    Pair<Integer, Integer> durability;
    Pair<Integer, Integer> levelRange;
    Recipe recipe;


    public CraftedItem() {}

    @Override
    public SkillPoints getBonusSkillPoints(boolean onlyReal) {
        if (onlyReal) return new SkillPoints();
        else return super.getBonusSkillPoints(false);
    }

    @Override
    public int getHealth() {
        int base = baseHealth.second();
        int raw = getIdentification(Identification.RAW_HEALTH).getIdPercent(100);
        return base + raw;
    }

    public String getPrintable() {
        StringBuilder sb = new StringBuilder();

        sb.append("crafted ").append(recipe.getItemType()).append("\n");
        sb.append("health: ").append(getHealth()).append("\n");
        sb.append("combat level: ").append(levelRange).append("\n");
        sb.append(requirements).append("\n");
        sb.append("Identifications:").append("\n");

        for (Map.Entry<Identification, IdentificationData> entry : identifications.entrySet()) {
            sb.append("   ") // three spaces
                    .append(entry.getKey())
                    .append(": ")
                    .append(entry.getValue())
                    .append("\n");
        }

        sb.append("durability: ").append(durability);

        return sb.toString();
    }
}
