package sidly.build_maker;

import sidly.build_maker.enums.*;
import sidly.build_maker.enums.sub_types.*;

import java.util.List;
import java.util.Map;
import java.util.Set;

public class ItemApiResponse {
    public static class Item {
        public String internalName;
        public ItemType type;

        public WeaponType weaponType;
        public IngredientType ingredientType;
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
        public List<Craftable> craftable; // materials, ig its what the material can be used to craft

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
        }

        public static class IngredientPositionModifiers {
            public int left;
            public int right;
            public int above;
            public int under;
            public int touching;
            public int not_touching;
        }

        public static class ItemOnlyIDs {
            public int durabilityModifier;
            public int strengthRequirement;
            public int dexterityRequirement;
            public int intelligenceRequirement;
            public int defenceRequirement;
            public int agilityRequirement;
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
            public List<CraftingType> skills; // ingredients

            public static class LevelRange {
                public int min;
                public int max;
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
            public int min;
            public int max;
            public int raw;
        }
    }
}
