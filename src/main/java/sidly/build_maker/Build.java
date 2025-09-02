package sidly.build_maker;

import java.util.List;

public class Build {
    public WynnItem weapon;
    public WynnItem helmet;
    public WynnItem chestPlate;
    public WynnItem leggings;
    public WynnItem boots;
    public WynnItem ring1;
    public WynnItem ring2;
    public WynnItem bracelet;
    public WynnItem necklace;

    public List<WynnItem> getAllItems() {
        return List.of(weapon, helmet, chestPlate, leggings, boots, ring1, ring2, bracelet, necklace);
    }

    public double fitness() {
        if (!meetsRequirements()) return 0;
        return calculateEhp();
    }

    //TODO
    public boolean meetsRequirements() {
        int strength = 0, dexterity = 0, intelligence = 0, defence = 0, agility = 0;

        for (WynnItem item : getAllItems()) {
            if (item == null || item.requirements == null) continue;
            strength     += item.requirements.strength;
            dexterity    += item.requirements.dexterity;
            intelligence += item.requirements.intelligence;
            defence      += item.requirements.defence;
            agility      += item.requirements.agility;
        }

        // Build must meet each item's requirements
        for (WynnItem item : getAllItems()) {
            if (item == null || item.requirements == null) continue;
            if (strength     < item.requirements.strength) return false;
            if (dexterity    < item.requirements.dexterity) return false;
            if (intelligence < item.requirements.intelligence) return false;
            if (defence      < item.requirements.defence) return false;
            if (agility      < item.requirements.agility) return false;
        }
        return true;
    }

    public double calculateEhp() {
        int totalHealth = 0, totalDefence = 0, totalAgility = 0;

        for (WynnItem item : getAllItems()) {
            if (item == null) continue;
            totalHealth  += item.getHealth();
            totalDefence += item.getAgility();
            totalAgility += item.getDefence();
        }

        double dmgReduction = CalculationUtils.getDamageReduction(totalDefence);
        double dodgeChance  = CalculationUtils.getDodgeChance(totalAgility);

        double ehp = totalHealth / (1 - (dmgReduction / 100.0));


        // Factor in dodge (90% reduction chance)
        ehp /= (1 - (dodgeChance / 100) * 0.9);

        return ehp;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();

        if (weapon != null) sb.append("Weapon: ").append(weapon.internalName).append("\n");
        if (helmet != null) sb.append("Helmet: ").append(helmet.internalName).append("\n");
        if (chestPlate != null) sb.append("Chestplate: ").append(chestPlate.internalName).append("\n");
        if (leggings != null) sb.append("Leggings: ").append(leggings.internalName).append("\n");
        if (boots != null) sb.append("Boots: ").append(boots.internalName).append("\n");
        if (ring1 != null) sb.append("Ring 1: ").append(ring1.internalName).append("\n");
        if (ring2 != null) sb.append("Ring 2: ").append(ring2.internalName).append("\n");
        if (bracelet != null) sb.append("Bracelet: ").append(bracelet.internalName).append("\n");
        if (necklace != null) sb.append("Necklace: ").append(necklace.internalName).append("\n");

        return sb.toString();
    }

}
