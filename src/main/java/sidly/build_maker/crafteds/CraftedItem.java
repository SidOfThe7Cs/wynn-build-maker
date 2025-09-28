package sidly.build_maker.crafteds;

import sidly.build_maker.WynnItem;
import sidly.build_maker.build.Pair;
import sidly.build_maker.build.SkillPoints;
import sidly.build_maker.enums.Identification;

import java.util.Map;
import java.util.Objects;

public class CraftedItem extends WynnItem {
    public Pair<Integer, Integer> baseHealth;
    public Pair<Integer, Integer> durability;
    public Pair<Integer, Integer> levelRange;
    public Recipe recipe;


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

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();

        sb.append("crafted ").append(recipe.getType()).append("\n");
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

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof CraftedItem other)) return false;

        return  Objects.equals(this.baseHealth, other.baseHealth) &&
                Objects.equals(this.durability, other.durability) &&
                Objects.equals(this.levelRange, other.levelRange) &&
                Objects.equals(this.requirements, other.requirements) &&
                Objects.equals(this.identifications, other.identifications);
    }

    @Override
    public int hashCode() {
        return Objects.hash(
                baseHealth,
                durability,
                levelRange,
                requirements,
                identifications
        );
    }

    public String toStringShortened() {
        StringBuilder sb = new StringBuilder();

        sb.append("durabilityRemaining=").append(durability.toStringAsRange()).append("\n");
        if (!identifications.isEmpty()) {
            boolean appended = false;
            for (Map.Entry<Identification, IdentificationData> entry : identifications.entrySet()) {
                IdentificationData data = entry.getValue();
                if (data.getIdPercent(0) != 0 || data.getIdPercent(100) != 0) {
                    sb.append(entry.getKey()).append("=").append(data.toStringAsRange()).append(" ");
                    appended = true;
                }
            }
            if (appended) sb.append("\n"); // only add newline if something was appended
        }
        if (!requirements.isEmpty()) {
            sb.append("Requirements: ").append(requirements.toStringInline()).append("\n");
        }

        return sb.toString();
    }
}
