package sidly.build_maker;

import sidly.build_maker.enums.ItemType;

import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;

public class Build {
    public WynnItem weapon = null;
    public WynnItem boots = null;
    public WynnItem leggings = null;
    public WynnItem chestplate = null;
    public WynnItem helmet = null;
    public WynnItem necklace = null;
    public WynnItem bracelet = null;
    public WynnItem ring2 = null;
    public WynnItem ring1 = null;

    public void setWeapon(WynnItem weapon) {
        this.weapon = weapon;
    }

    public void setBoots(WynnItem boots) {
        this.boots = boots;
    }

    public void setChestplate(WynnItem chestplate) {
        this.chestplate = chestplate;
    }

    public void setLeggings(WynnItem leggings) {
        this.leggings = leggings;
    }

    public void setHelmet(WynnItem helmet) {
        this.helmet = helmet;
    }

    public void setNecklace(WynnItem necklace) {
        this.necklace = necklace;
    }

    public void setRing2(WynnItem ring2) {
        this.ring2 = ring2;
    }

    public void setBracelet(WynnItem bracelet) {
        this.bracelet = bracelet;
    }

    public void setRing1(WynnItem ring1) {
        this.ring1 = ring1;
    }

    public Build() {}

    public Build(WynnItem weapon) {
        this.weapon = weapon;
    }

    public Build(Build other) {
        this.weapon     = other.weapon;
        this.boots      = other.boots;
        this.leggings   = other.leggings;
        this.chestplate = other.chestplate;
        this.helmet     = other.helmet;
        this.necklace   = other.necklace;
        this.bracelet   = other.bracelet;
        this.ring1      = other.ring1;
        this.ring2      = other.ring2;
    }

    public List<WynnItem> getAllItems() {
        return Stream.of(weapon, helmet, chestplate, leggings, boots, ring1, ring2, bracelet, necklace)
                .filter(Objects::nonNull)
                .toList();
    }

    public SkillPoints getBonusSkillPoints () {
        List<WynnItem> allItems = getAllItems();
        for (WynnItem item : allItems) {
            if (item.type == ItemType.ARMOUR || item.type == ItemType.ACCESSORY) {

            }
        }
        return null;
    }

    public SkillPoints getBonusVanitySkillPoints () {
        List<WynnItem> allItems = getAllItems();
        for (WynnItem item : allItems) {

        }
        return null;

    }

    public double fitness() {
        if (!meetsRequirements()) return 0;
        return calculateEhp();
    }

    //TODO
    public boolean meetsRequirements() {
        int strength = 0, dexterity = 0, intelligence = 0, defence = 0, agility = 0;

        for (WynnItem item : getAllItems()) {
            if (item.requirements == null) continue;
            strength     += item.requirements.strength;
            dexterity    += item.requirements.dexterity;
            intelligence += item.requirements.intelligence;
            defence      += item.requirements.defence;
            agility      += item.requirements.agility;
        }

        // Build must meet each item's requirements
        for (WynnItem item : getAllItems()) {
            if (item.requirements == null) continue;
            if (strength     < item.requirements.strength) return false;
            if (dexterity    < item.requirements.dexterity) return false;
            if (intelligence < item.requirements.intelligence) return false;
            if (defence      < item.requirements.defence) return false;
            if (agility      < item.requirements.agility) return false;
        }
        return true;
    }

    public double calculateEhp() {
        int totalHealth = 0, totalDefence = 130, totalAgility = 130;

        for (WynnItem item : getAllItems()) {
            totalHealth  += item.getHealth();
            totalDefence += item.getAgility();
            totalAgility += item.getDefence();
        }

        double dmgReduction = CalculationUtils.getDamageReduction(totalDefence);
        double dodgeChance  = CalculationUtils.getDodgeChance(totalAgility);

        double ehp = totalHealth / (1 - (dmgReduction / 100.0));

        // TODO factor in class ehp scaling (like shaman takes 30% more dmg etc...)

        // Factor in dodge (90% reduction chance)
        ehp /= (1 - (dodgeChance / 100) * 0.9);

        return ehp;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();

        if (weapon != null) sb.append("Weapon: ").append(weapon.internalName).append("\n");
        if (helmet != null) sb.append("Helmet: ").append(helmet.internalName).append("\n");
        if (chestplate != null) sb.append("Chestplate: ").append(chestplate.internalName).append("\n");
        if (leggings != null) sb.append("Leggings: ").append(leggings.internalName).append("\n");
        if (boots != null) sb.append("Boots: ").append(boots.internalName).append("\n");
        if (ring1 != null) sb.append("Ring 1: ").append(ring1.internalName).append("\n");
        if (ring2 != null) sb.append("Ring 2: ").append(ring2.internalName).append("\n");
        if (bracelet != null) sb.append("Bracelet: ").append(bracelet.internalName).append("\n");
        if (necklace != null) sb.append("Necklace: ").append(necklace.internalName).append("\n");

        return sb.toString();
    }

}
