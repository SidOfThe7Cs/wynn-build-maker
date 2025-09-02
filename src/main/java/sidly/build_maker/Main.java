package sidly.build_maker;

import sidly.build_maker.GA.BuildOptimizer;
import sidly.build_maker.enums.Identification;
import sidly.build_maker.enums.ItemType;
import sidly.build_maker.enums.sub_types.AccessoryType;
import sidly.build_maker.enums.sub_types.ArmourType;
import sidly.build_maker.enums.sub_types.WeaponType;
import sidly.build_maker.WynnItem.IdentificationData;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class Main {

    public static Map<String, WynnItem> itemDatabase;
    public static Map<ItemType, Set<WynnItem>> itemsByType = new EnumMap<>(ItemType.class);
    public static Map<WeaponType, Set<WynnItem>> weaponsBySubType = new EnumMap<>(WeaponType.class);
    public static Map<ArmourType, Set<WynnItem>> armourBySubType = new EnumMap<>(ArmourType.class);
    public static Map<AccessoryType, Set<WynnItem>> accessoriesBySubType = new EnumMap<>(AccessoryType.class);
    public static Map<Identification, Set<WynnItem>> itemsByIdentification = new EnumMap<>(Identification.class);

    public static void main(String[] args) {
        populateDatabases();

        Build testBuild = new Build();
        testBuild.weapon = itemDatabase.get("Guardian");
        testBuild.helmet = itemDatabase.get("Heroism");
        testBuild.chestPlate = itemDatabase.get("Rekkr");
        testBuild.leggings = itemDatabase.get("Second Wind");
        testBuild.boots = itemDatabase.get("Statue");
        testBuild.ring1 = itemDatabase.get("Kaze");
        testBuild.ring2 = itemDatabase.get("Diamond Solar Ring");
        testBuild.bracelet = itemDatabase.get("Fortitude");
        testBuild.necklace = itemDatabase.get("Diamond Solar Necklace");

        System.out.println(testBuild.calculateEhp());

    }

    private static void createBuild() {
    }

    public static void populateDatabases(){
        itemDatabase = ApiUtils.getItemDatabase();

        // loop through all items in the database
        for (WynnItem item : itemDatabase.values()) {
            ItemType type = item.type;

            // === Fill byType ===
            itemsByType.computeIfAbsent(type, k -> new HashSet<>()).add(item);

            // === Fill subtype maps ===
            switch (type) {
                case ARMOUR -> {
                    ArmourType armourType = item.armourType;
                    if (armourType != null) {
                        armourBySubType.computeIfAbsent(armourType, k -> new HashSet<>()).add(item);
                    }
                }
                case ACCESSORY -> {
                    AccessoryType accessoryType = item.accessoryType;
                    if (accessoryType != null) {
                        accessoriesBySubType.computeIfAbsent(accessoryType, k -> new HashSet<>()).add(item);
                    }
                }
                case WEAPON -> {
                    WeaponType weaponType = item.weaponType;
                    if (weaponType != null) {
                        weaponsBySubType.computeIfAbsent(weaponType, k -> new HashSet<>()).add(item);
                    }
                }
            }
        }
    }
    @SuppressWarnings("unchecked")
    public static <T> Set<T> getAllOptions(
            Map<String, WynnItem> items,
            java.util.function.Function<WynnItem, ?> mapper) {

        return items.values().stream()
                .map(mapper)
                .filter(Objects::nonNull)
                .flatMap(value -> {
                    if (value instanceof Collection<?> col) {
                        return ((Collection<T>) col).stream();
                    } else {
                        return Stream.of((T) value);
                    }
                })
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
    }


    public static Set<String> searchDB(Map<String, WynnItem> itemDatabase, String query) {
        Set<String> options = new HashSet<>();
        for (String entry : itemDatabase.keySet()) {
            if (entry.contains(query)) options.add(entry);
        }
        return options;
    }

}

/*
TODO
class ehp scaling
 */