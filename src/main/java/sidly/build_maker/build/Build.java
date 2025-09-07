package sidly.build_maker.build;

import sidly.build_maker.CalculationUtils;
import sidly.build_maker.WynnItem;
import sidly.build_maker.enums.Identification;
import sidly.build_maker.enums.ItemType;
import sidly.build_maker.wynnBuilder.Encoder;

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
    public SkillPoints manualAssigned = new SkillPoints();

    public WynnItem getWeapon() {
        return weapon;
    }

    public WynnItem getBoots() {
        return boots;
    }

    public WynnItem getLeggings() {
        return leggings;
    }

    public WynnItem getChestplate() {
        return chestplate;
    }

    public WynnItem getHelmet() {
        return helmet;
    }

    public WynnItem getNecklace() {
        return necklace;
    }

    public WynnItem getBracelet() {
        return bracelet;
    }

    public WynnItem getRing2() {
        return ring2;
    }

    public WynnItem getRing1() {
        return ring1;
    }

    public SkillPoints getManualAssigned() {
        return manualAssigned;
    }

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
        this.manualAssigned = other.manualAssigned;
    }

    public List<WynnItem> getAllItems() {
        return Stream.of(weapon, helmet, chestplate, leggings, boots, ring1, ring2, bracelet, necklace)
                .filter(Objects::nonNull)
                .toList();
    }

    public SkillPoints getRealSkillPoints () {
        List<WynnItem> allItems = getAllItems();
        SkillPoints bonusSp = new SkillPoints();
        for (WynnItem item : allItems) {
            if (item.type == ItemType.ARMOUR || item.type == ItemType.ACCESSORY) {
                bonusSp.add(item.getBonusSkillPoints());
            }
        }
        return bonusSp;
    }

    public SkillPoints getAllSkillPoints () {
        List<WynnItem> allItems = getAllItems();
        SkillPoints bonusSp = new SkillPoints();
        for (WynnItem item : allItems) {
            bonusSp.add(item.getBonusSkillPoints());
        }
        return SkillPoints.add(bonusSp, manualAssigned);
    }

    public int getIdentification(Identification id) {
        int total = 0;
        List<WynnItem> allItems = getAllItems();
        for (WynnItem item : allItems) {
            total += item.getIdentification(id).max;
        }
        return total;
    }

    public SkillPoints getSkillPointsReqs() {
        List<WynnItem> allItems = getAllItems();
        SkillPoints reqs = new SkillPoints();

        for (WynnItem item : allItems) {
            SkillPoints itemReqs = item.getSkillPointReqs();
            reqs.strength   = Math.max(reqs.strength,   itemReqs.strength);
            reqs.dexterity  = Math.max(reqs.dexterity,  itemReqs.dexterity);
            reqs.intelligence = Math.max(reqs.intelligence, itemReqs.intelligence);
            reqs.defence    = Math.max(reqs.defence,    itemReqs.defence);
            reqs.agility    = Math.max(reqs.agility,    itemReqs.agility);
        }

        return reqs;
    }

    public boolean meetsRequirements(boolean guildTome) {
        SkillPoints reqs = getSkillPointsReqs();
        SkillPoints real = getRealSkillPoints();
        int maxPoints = guildTome ? 204 : 200;
        int pointsNeeded = reqs.totalPositive() - real.totalPositive();
        if (pointsNeeded > maxPoints) return false;


        return true;
    }

    public double calculateEhp() {
        int totalHealth = 0;

        boolean assumeConsu = false;
        SkillPoints totalSp = assumeConsu ? SkillPoints.add(getAllSkillPoints(), new SkillPoints(30, 36, 24, 30, 30)) : getAllSkillPoints();
        for (WynnItem item : getAllItems()) totalHealth += item.getHealth();

        double dmgReduction = CalculationUtils.getDamageReduction(totalSp.defence);
        double dodgeChance  = CalculationUtils.getDodgeChance(totalSp.agility);

        double ehp = totalHealth / (1 - (dmgReduction / 100.0));

        // TODO factor in class ehp scaling (like shaman takes 30% more dmg etc...)

        // Factor in dodge (90% reduction chance)
        ehp /= (1 - (dodgeChance / 100) * 0.9);

        return ehp;
    }

    public void calculateManualSkillPoints(boolean guildTome) {
        SkillPoints reqs   = getSkillPointsReqs();  // points required for items
        SkillPoints realSp = getRealSkillPoints();  // points already granted by items & weapons

        // Determine how many points we still need to meet item requirements
        SkillPoints reqToAssign = SkillPoints.subtract(reqs, realSp);

        int remainingTotal = guildTome ? 204 : 200; // max assignable manual points

        // Start by clamping each stat to max 100 and reduce remaining total
        int strength  = Math.min(reqToAssign.strength, 100);
        remainingTotal -= strength;

        int dexterity = Math.min(reqToAssign.dexterity, Math.min(100, remainingTotal));
        remainingTotal -= dexterity;

        int intelligence = Math.min(reqToAssign.intelligence, Math.min(100, remainingTotal));
        remainingTotal -= intelligence;

        int defence = Math.min(reqToAssign.defence, Math.min(100, remainingTotal));
        remainingTotal -= defence;

        int agility = Math.min(reqToAssign.agility, Math.min(100, remainingTotal));
        remainingTotal -= agility;

        // Initialize manualAssigned with current assigned points
        manualAssigned = new SkillPoints(strength, dexterity, intelligence, defence, agility);

        // Allocate remaining points optimally, but never exceed 100 per stat
        while (remainingTotal > 0) {
            SkillPoints originalSp = new SkillPoints(manualAssigned);

            int canAddDef = Math.min(100 - manualAssigned.defence, remainingTotal);
            int canAddAgi = Math.min(100 - manualAssigned.agility, remainingTotal);

            if (canAddDef <= 0 && canAddAgi <= 0) break; // all stats capped

            // Try adding 1 point to defence
            if (canAddDef > 0) manualAssigned.defence += 1;
            double ehpIfDef = calculateEhp();
            manualAssigned = new SkillPoints(originalSp); // reset

            // Try adding 1 point to agility
            if (canAddAgi > 0) manualAssigned.agility += 1;
            double ehpIfAgi = calculateEhp();
            manualAssigned = new SkillPoints(originalSp); // reset

            // Apply the better point
            if (ehpIfDef > ehpIfAgi && canAddDef > 0) {
                manualAssigned.defence += 1;
            } else if (canAddAgi > 0) {
                manualAssigned.agility += 1;
            }

            remainingTotal--;
        }
    }

    public static Build mergeBuilds(Build buildA, Build buildB) {
        Build build = new Build();

        // All equipment slots in Build
        String[] slots = {
                "weapon", "helmet", "chestplate", "leggings", "boots",
                "ring1", "ring2", "bracelet", "necklace"
        };

        try {
            for (String slot : slots) {
                var field = Build.class.getDeclaredField(slot);
                field.setAccessible(true);

                Object itemA = field.get(buildA);
                Object itemB = field.get(buildB);

                if (itemA != null && itemB != null && !itemA.equals(itemB)) {
                    throw new IllegalArgumentException(
                            "Conflict in " + slot + " slot: " + itemA + " vs " + itemB
                    );
                }

                Object merged = (itemB != null) ? itemB : itemA;
                field.set(build, merged);
            }
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException("Error merging builds", e);
        }

        return build;
    }

    public String getWynnbuilderLink() {
        return "https://wynnbuilder.github.io/builder/#" + Encoder.encodeBuild(this);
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
        sb.append("Assign ").append(this.manualAssigned).append("\n");

        return sb.toString();
    }

    public String toStringInline() {
        StringBuilder sb = new StringBuilder();

        if (weapon != null) sb.append("Weapon: ").append(weapon.internalName).append(", ");
        if (helmet != null) sb.append("Helmet: ").append(helmet.internalName).append(", ");
        if (chestplate != null) sb.append("Chestplate: ").append(chestplate.internalName).append(", ");
        if (leggings != null) sb.append("Leggings: ").append(leggings.internalName).append(", ");
        if (boots != null) sb.append("Boots: ").append(boots.internalName).append(", ");
        if (ring1 != null) sb.append("Ring 1: ").append(ring1.internalName).append(", ");
        if (ring2 != null) sb.append("Ring 2: ").append(ring2.internalName).append(", ");
        if (bracelet != null) sb.append("Bracelet: ").append(bracelet.internalName).append(", ");
        if (necklace != null) sb.append("Necklace: ").append(necklace.internalName).append(", ");

        if (!sb.isEmpty()) {
            sb.setLength(sb.length() - 2); // remove last ", "
        }

        return sb.toString();
    }

}
