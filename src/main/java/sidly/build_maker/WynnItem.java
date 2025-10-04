package sidly.build_maker;

import sidly.build_maker.build.SkillPoints;
import sidly.build_maker.enums.*;
import sidly.build_maker.enums.sub_types.*;

import java.util.*;

public class WynnItem {
    public String name;

    public String internalName;
    public ItemType type;

    public WeaponType weaponType;
    public MaterialType materialType;
    public CharmType charmType;
    public TomeType tomeType;
    public AccessoryType accessoryType;
    public ToolType toolType;
    public ArmourType armourType;

    public Icon icon;
    public boolean identifier;
    public boolean identified;
    public boolean allowCraftsman;

    // Variable keys depending on type
    public ArmourMaterial armourMaterial; // Armours
    public AttackSpeed attackSpeed; // Weapons
    public int averageDps; // Weapons
    public int gatheringSpeed; // Tools
    public int tier; // Ingredients and Materials
    public Rarity rarity; // Normal items

    public ConsumableOnlyIDs consumableOnlyIDs; // Ingredients
    public IngredientPositionModifiers ingredientPositionModifiers;  // Ingredients
    public ItemOnlyIDs itemOnlyIDs;  // Ingredients

    public Map<MajorId, String> majorIds; // majorId -> description  #Uses API Markup parser
    public List<CraftableType> craftable;

    public int powderSlots;
    public String lore;
    public DropRestriction dropRestriction;
    public Restriction restrictions;
    public boolean raidReward;
    public DropMeta dropMeta;
    public List<DroppedBy> droppedBy;
    public Requirements requirements;
    public Map<Identification, IdentificationData> base;
    public Map<Identification, IdentificationData> identifications;

    public IdentificationData getIdentification(Identification id) {
        IdentificationData dataBase = (base == null) ? new IdentificationData() : base.get(id);
        IdentificationData dataId = (identifications == null) ? new IdentificationData() : identifications.get(id);

        return IdentificationData.add(dataBase, dataId);
    }

    public int getHealth() {
        int base = getIdentification(Identification.BASE_HEALTH).max;
        int raw = getIdentification(Identification.RAW_HEALTH).max;
        return base + raw;
    }

    public SkillPoints getBonusSkillPoints(boolean onlyReal) {
        if (onlyReal) {
            if (type == ItemType.WEAPON) return new SkillPoints();
        }
        return new SkillPoints(
                getIdentification(Identification.RAW_STRENGTH).max,
                getIdentification(Identification.RAW_DEXTERITY).max,
                getIdentification(Identification.RAW_INTELLIGENCE).max,
                getIdentification(Identification.RAW_DEFENCE).max,
                getIdentification(Identification.RAW_AGILITY).max
        );
    }


    @Override
    public String toString() {
        return this.name;
    }


    @Override
    public boolean equals(Object obj) {
        if (obj instanceof WynnItem item) {
            return this.name.equals(item.name);
        }
        return false;
    }

    public SkillPoints getSkillPointReqs() {
        if (requirements != null) { return new SkillPoints(requirements.strength, requirements.dexterity, requirements.intelligence, requirements.defence, requirements.agility);
        } else return new SkillPoints();
    }

    // Nested Classes
    public static class Icon {
        public Value value;
        public String format;

        public static class Value {
            public String id;
            public String name;
            public CustomModelData customModelData;

            // if it's just a string, it will be stored here
            public String asString;

            public static class CustomModelData {
                public Integer asNumber;
                public List<Integer> rangeDispatch;
            }
        }
    }

    public static class DroppedBy {
        String name;
        List<Coords> coords;
    }

    public static class ConsumableOnlyIDs {
        public int duration;
        public int charges;

        public ConsumableOnlyIDs(int duration, int charges) {
            this.duration = duration;
            this.charges = charges;
        }
        public ConsumableOnlyIDs() {
            this.duration = 0;
            this.charges = 0;
        }

        public ConsumableOnlyIDs add(ConsumableOnlyIDs other) {
            return new ConsumableOnlyIDs(this.duration + other.duration, this.charges + other.charges);
        }

        @Override
        public String toString(){
            return "[duration: " + duration + " charges: " + charges + "]";
        }
    }

    public static class IngredientPositionModifiers {
        public int left;
        public int right;
        public int above;
        public int under;
        public int touching;
        public int not_touching;

        public boolean hasAny() {
            return left != 0 || right != 0 || above != 0 || under != 0 || touching != 0 || not_touching != 0;
        }
        public Double[] getMultipliers(int index) {
            return getMultipliers(index, 2, 6);
        }
        private Double[] getMultipliers(int index, int width, int length) {
            Double[] multipliers = new Double[length];
            Arrays.fill(multipliers, 0.0);

            if (!this.hasAny()) return multipliers;

            // Apply each modifier to the relevant indexes
            if (this.left != 0) {
                for (int i : getAdjacentIndexes(index, width, length, Direction.LEFT)) {
                    multipliers[i] += this.left / 100.0;
                }
            }

            if (this.right != 0) {
                for (int i : getAdjacentIndexes(index, width, length, Direction.RIGHT)) {
                    multipliers[i] += this.right / 100.0;
                }
            }

            if (this.above != 0) {
                for (int i : getAdjacentIndexes(index, width, length, Direction.ABOVE)) {
                    multipliers[i] += this.above / 100.0;
                }
            }

            if (this.under != 0) {
                for (int i : getAdjacentIndexes(index, width, length, Direction.BELOW)) {
                    multipliers[i] += this.under / 100.0;
                }
            }

            if (this.touching != 0) {
                for (int i : getAdjacentIndexes(index, width, length, Direction.TOUCHING)) {
                    multipliers[i] += this.touching / 100.0;
                }
            }

            if (this.not_touching != 0) {
                for (int i : getAdjacentIndexes(index, width, length, Direction.NOT_TOUCHING)) {
                    multipliers[i] += this.not_touching / 100.0;
                }
            }

            return multipliers;
        }

        public static List<Integer> getAdjacentIndexes(int index, Direction type) {
            return getAdjacentIndexes(index, 2, 6, type);
        }
        private static List<Integer> getAdjacentIndexes(int index, int width, int length, Direction type) {
            List<Integer> result = new ArrayList<>();

            int height = (int) Math.ceil((double) length / width);
            int row = index / width;
            int col = index % width;

            switch (type) {
                case LEFT:
                    for (int c = col - 1; c >= 0; c--) {
                        result.add(row * width + c);
                    }
                    break;

                case RIGHT:
                    for (int c = col + 1; c < width; c++) {
                        int idx = row * width + c;
                        if (idx < length) result.add(idx);
                    }
                    break;

                case ABOVE:
                    for (int r = row - 1; r >= 0; r--) {
                        int idx = r * width + col;
                        result.add(idx);
                    }
                    break;

                case BELOW:
                    for (int r = row + 1; r < height; r++) {
                        int idx = r * width + col;
                        if (idx < length) result.add(idx);
                    }
                    break;
                case TOUCHING:
                    // Left
                    if (col > 0) result.add(index - 1);
                    // Right
                    if (col < width - 1 && index + 1 < length) result.add(index + 1);
                    // Above
                    if (row > 0) result.add(index - width);
                    // Below
                    if (row < height - 1 && index + width < length) result.add(index + width);
                    break;
                case NOT_TOUCHING:
                    for (int i = 0; i < length; i++) {
                        if (i == index) continue;
                        if (!getAdjacentIndexes(index, width, length, Direction.TOUCHING).contains(i)) {
                            result.add(i);
                        }
                    }
                    break;
            }

            return result;
        }

        public enum Direction {
            LEFT,
            RIGHT,
            ABOVE,
            BELOW,
            TOUCHING,
            NOT_TOUCHING
        }

    }

    public static class ItemOnlyIDs {
        public int durabilityModifier;
        public int strengthRequirement;
        public int dexterityRequirement;
        public int intelligenceRequirement;
        public int defenceRequirement;
        public int agilityRequirement;

        public ItemOnlyIDs() {
            this.durabilityModifier = 0;
            this.strengthRequirement = 0;
            this.dexterityRequirement = 0;
            this.intelligenceRequirement = 0;
            this.defenceRequirement = 0;
            this.agilityRequirement = 0;
        }

        public ItemOnlyIDs add(ItemOnlyIDs other) {
            ItemOnlyIDs ids = new ItemOnlyIDs();
            ids.durabilityModifier = this.durabilityModifier + other.durabilityModifier;
            ids.strengthRequirement = this.strengthRequirement + other.strengthRequirement;
            ids.dexterityRequirement = this.dexterityRequirement + other.dexterityRequirement;
            ids.intelligenceRequirement = this.intelligenceRequirement + other.intelligenceRequirement;
            ids.defenceRequirement = this.defenceRequirement + other.defenceRequirement;
            ids.agilityRequirement = this.agilityRequirement + other.agilityRequirement;
            return ids;
        }

        public ItemOnlyIDs applyMetaIngMultiplier(double multiplier) {
            ItemOnlyIDs ids = new ItemOnlyIDs();
            ids.durabilityModifier = this.durabilityModifier;
            ids.strengthRequirement = (int) Math.floor(this.strengthRequirement * multiplier);
            ids.dexterityRequirement = (int) Math.floor(this.dexterityRequirement * multiplier);
            ids.intelligenceRequirement = (int) Math.floor(this.intelligenceRequirement * multiplier);
            ids.defenceRequirement = (int) Math.floor(this.defenceRequirement * multiplier);
            ids.agilityRequirement = (int) Math.floor(this.agilityRequirement * multiplier);
            return ids;
        }

        public SkillPoints getAsSp() {
            return new SkillPoints(
                    this.strengthRequirement,
                    this.dexterityRequirement,
                    this.intelligenceRequirement,
                    this.defenceRequirement,
                    this.agilityRequirement
            );
        }

        @Override
        public String toString() {
            StringBuilder sb = new StringBuilder();

            if (durabilityModifier != 0) sb.append("durabilityModifier: ").append(durabilityModifier / 1000.0).append("\n");
            if (strengthRequirement != 0) sb.append("strengthRequirement: ").append(strengthRequirement).append("\n");
            if (dexterityRequirement != 0) sb.append("dexterityRequirement: ").append(dexterityRequirement).append("\n");
            if (intelligenceRequirement != 0) sb.append("intelligenceRequirement: ").append(intelligenceRequirement).append("\n");
            if (defenceRequirement != 0) sb.append("defenceRequirement: ").append(defenceRequirement).append("\n");
            if (agilityRequirement != 0) sb.append("agilityRequirement: ").append(agilityRequirement).append("\n");

            return sb.toString().trim();
        }

    }

    public static class DropMeta {
        public Coords coordinates; // x, y, z
        public DropMetaName name;
        public Set<DropMetaType> type;
        public DropMetaEvent event;

    }

    public static class Requirements {
        public int level;
        public LevelRange levelRange;
        public int strength;
        public int dexterity;
        public int intelligence;
        public int defence;
        public int agility;
        public Quest quest;
        public ClassList classRequirement;
        public List<CraftingStation> skills; // ingredients

        public SkillPoints getSp() {
            return new SkillPoints(
                    this.strength,
                    this.dexterity,
                    this.intelligence,
                    this.defence,
                    this.agility
            );
        }

        public static class LevelRange {
            public int min;
            public int max;

            @Override
            public boolean equals(Object o) {
                if (this == o) return true;
                if (!(o instanceof LevelRange that)) return false;
                return min == that.min && max == that.max;
            }

            @Override
            public int hashCode() {
                return Objects.hash(min, max);
            }

            @Override
            public String toString() {
                return min + "-" + max;
            }

            public String toStringAsRange() {
                if (min == max) return String.valueOf(min);
                return min + "to" + max;
            }
        }

        public Requirements(ItemOnlyIDs other) {
            this.strength = other.strengthRequirement;
            this.dexterity = other.dexterityRequirement;
            this.intelligence = other.intelligenceRequirement;
            this.defence = other.defenceRequirement;
            this.agility = other.agilityRequirement;
        }

        public boolean isEmpty() {
            return  level == 0 &&
                    levelRange == null &&
                    strength <= 0 &&
                    dexterity <= 0 &&
                    intelligence <= 0 &&
                    defence <= 0 &&
                    agility <= 0 &&
                    quest == null &&
                    classRequirement == null &&
                    (skills == null || skills.isEmpty());
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof Requirements other)) return false;
            return level == other.level &&
                    strength == other.strength &&
                    dexterity == other.dexterity &&
                    intelligence == other.intelligence &&
                    defence == other.defence &&
                    agility == other.agility &&
                    quest == other.quest &&
                    classRequirement == other.classRequirement &&
                    Objects.equals(levelRange, other.levelRange) &&
                    Objects.equals(skills, other.skills);
        }

        @Override
        public int hashCode() {
            return Objects.hash(level, levelRange, strength, dexterity, intelligence,
                    defence, agility, quest, classRequirement, skills);
        }

        @Override
        public String toString() {
            StringBuilder sb = new StringBuilder("Requirements:\n");

            if (level > 0) sb.append("   level: ").append(level).append("\n");
            if (levelRange != null) sb.append("   levelRange: ").append(levelRange).append("\n");
            if (strength > 0) sb.append("   strength: ").append(strength).append("\n");
            if (dexterity > 0) sb.append("   dexterity: ").append(dexterity).append("\n");
            if (intelligence > 0) sb.append("   intelligence: ").append(intelligence).append("\n");
            if (defence > 0) sb.append("   defence: ").append(defence).append("\n");
            if (agility > 0) sb.append("   agility: ").append(agility).append("\n");
            if (quest != null) sb.append("   quest: ").append(quest).append("\n");
            if (classRequirement != null) sb.append("   classRequirement: ").append(classRequirement).append("\n");
            if (skills != null && !skills.isEmpty()) sb.append("   skills: ").append(skills).append("\n");

            return sb.toString().trim();
        }

        public String toStringInline() {
            StringBuilder sb = new StringBuilder();

            if (level > 0) sb.append("level=").append(level).append(" ");
            if (levelRange != null) sb.append("levelRange=").append(levelRange.toStringAsRange()).append(" ");
            if (strength > 0) sb.append("strength=").append(strength).append(" ");
            if (dexterity > 0) sb.append("dexterity=").append(dexterity).append(" ");
            if (intelligence > 0) sb.append("intelligence=").append(intelligence).append(" ");
            if (defence > 0) sb.append("defence=").append(defence).append(" ");
            if (agility > 0) sb.append("agility=").append(agility).append(" ");
            if (quest != null) sb.append("quest=").append(quest).append(" ");
            if (classRequirement != null) sb.append("classRequirement=").append(classRequirement).append(" ");
            if (skills != null && !skills.isEmpty()) sb.append("skills=").append(skills).append(" ");

            return sb.toString().trim();
        }

    }

    public static class Coords {
        int x;
        int y;
        int z;

        @Override
        public String toString() {
            return "[" + x + ", " + y + ", " + z + "]";
        }
    }

    public static class IdentificationData {
        private int min;
        private int max;
        private int raw;

        public IdentificationData() {
            this.min = 0;
            this.max = 0;
            this.raw = 0;
        }

        public IdentificationData(int min, int max, int raw) {
            this.min = min;
            this.max = max;
            this.raw = raw;
        }

        public int getIdPercent(int percent) {
            return min + (max - min) * percent / 100;
        }

        public int getRaw() {
            return raw;
        }

        public void setMin(int min) {
            this.min = min;
        }

        public void setMax(int max) {
            this.max = max;
        }

        public void setRaw(int raw) {
            this.raw = raw;
        }

        public int getAverage() {
            return ((max - min) / 2) + min;
        }

        public IdentificationData add(IdentificationData other) {
            int min = this.min + other.min;
            int max = this.max + other.max;
            int raw = this.raw + other.raw;
            return new IdentificationData(min, max, raw);
        }

        public static IdentificationData add(IdentificationData a, IdentificationData b) {
            int min = (a != null ? a.min : 0) + (b != null ? b.min : 0);
            int max = (a != null ? a.max : 0) + (b != null ? b.max : 0);
            int raw = (a != null ? a.raw : 0) + (b != null ? b.raw : 0);
            return new IdentificationData(min, max, raw);
        }

        public IdentificationData applyMetaIngMultiplier(double multiplier) {
            int min = (int) Math.floor(this.min * multiplier);
            int max = (int) Math.floor(this.max * multiplier);
            int raw = (int) Math.floor(this.raw * multiplier);
            if (min > max) return new IdentificationData(max, min, raw); // happens on recipes that flip ingredients with negative ingredient effectiveness
            return new IdentificationData(min, max, raw);
        }

        @Override
        public boolean equals(Object obj) {
            if (this == obj) return true;
            if (!(obj instanceof IdentificationData other)) return false;
            return this.min == other.min &&
                    this.max == other.max &&
                    this.raw == other.raw;
        }

        @Override
        public int hashCode() {
            int result = Integer.hashCode(min);
            result = 31 * result + Integer.hashCode(max);
            result = 31 * result + Integer.hashCode(raw);
            return result;
        }

        @Override
        public String toString() {
            return "[min=" + min + ", max=" + max + ", raw=" + raw + "]";
        }

        public String toStringAsRange() {
            if (min == max) return String.valueOf(min);
            return min + "to" + max;
        }

    }
}
