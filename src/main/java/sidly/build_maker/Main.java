package sidly.build_maker;

import sidly.build_maker.UI.ScreenCreator;
import sidly.build_maker.enums.Identification;
import sidly.build_maker.enums.ItemType;
import sidly.build_maker.enums.sub_types.AccessoryType;
import sidly.build_maker.enums.sub_types.ArmourType;
import sidly.build_maker.enums.sub_types.WeaponType;

import java.util.*;
import java.util.function.BiConsumer;
import java.util.function.Function;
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

        ScreenCreator.createMainScreen();
        /*

        Build testBuild = new Build();
        testBuild.weapon = itemDatabase.get("Guardian");
        testBuild.helmet = itemDatabase.get("Heroism");
        testBuild.chestplate = itemDatabase.get("Soarfae");
        testBuild.leggings = itemDatabase.get("Second Wind");
        testBuild.boots = itemDatabase.get("Statue");
        testBuild.ring1 = itemDatabase.get("Diamond Solar Ring");
        testBuild.ring2 = itemDatabase.get("Diamond Solar Ring");
        testBuild.bracelet = itemDatabase.get("Diamond Solar Bracelet");
        testBuild.necklace = itemDatabase.get("Diamond Solar Necklace");
        testBuild.calculateManualSkillPoints();

        List<Build> builds = createBuild(Main::getEhpValue, 200, 5, itemDatabase.get("Guardian"));
        for (Build build : builds) {
            System.out.println(build);
        }


         */

    }

    public static List<Build> generateBuild(ValueFunction valueFunc, int perItem, int outputQuantity, WynnItem weapon) {
        Set<WynnItem> topWeapons = getTopItems(itemsByType.get(ItemType.WEAPON), valueFunc, perItem);
        Set<WynnItem> topHelmets = getTopItems(armourBySubType.get(ArmourType.HELMET), valueFunc, perItem);
        Set<WynnItem> topChestplates = getTopItems(armourBySubType.get(ArmourType.CHESTPLATE), valueFunc, perItem);
        Set<WynnItem> topLeggings = getTopItems(armourBySubType.get(ArmourType.LEGGINGS), valueFunc, perItem);
        Set<WynnItem> topBoots = getTopItems(armourBySubType.get(ArmourType.BOOTS), valueFunc, perItem);
        Set<WynnItem> topRings = getTopItems(accessoriesBySubType.get(AccessoryType.RING), valueFunc, perItem);
        Set<WynnItem> topBracelets = getTopItems(accessoriesBySubType.get(AccessoryType.BRACELET), valueFunc, perItem);
        Set<WynnItem> topNecklaces = getTopItems(accessoriesBySubType.get(AccessoryType.NECKLACE), valueFunc, perItem);

        List<Build> builds = new ArrayList<>();
        builds.add(new Build(weapon));
        System.out.println("starting");

        List<Build> builds1 = expand(builds, topBoots, Build::setBoots);
        builds1 = expand(builds1, topLeggings, Build::setLeggings);
        builds1 = prune(builds1, valueFunc, perItem);
        System.out.println("build1");

        List<Build> builds2 = expand(builds, topChestplates, Build::setChestplate);
        builds2 = expand(builds2, topHelmets, Build::setHelmet);
        builds2 = prune(builds2, valueFunc, perItem);
        System.out.println("build2");

        List<Build> builds3 = expand(builds, topNecklaces, Build::setNecklace);
        builds3 = expand(builds3, topBracelets, Build::setBracelet);
        builds3 = prune(builds3, valueFunc, perItem);
        System.out.println("build3");

        List<Build> builds4 = expand(builds, topRings, Build::setRing1);
        builds4 = expand(builds4, topRings, Build::setRing2);
        builds4 = prune(builds4, valueFunc, perItem);
        System.out.println("build4");


        List<Build> builds5 = combine(builds1, builds2);
        builds5 = prune(builds5, valueFunc, perItem * 2);
        System.out.println("build5");

        List<Build> builds6 = combine(builds3, builds4);
        builds6 = prune(builds6, valueFunc, perItem * 2);
        System.out.println("build6");


        List<Build> buildsF = combine(builds5, builds6);
        buildsF = prune(buildsF, valueFunc, outputQuantity);

        return buildsF;
    }

    private static List<Build> combine(List<Build> a, List<Build> b) {
        List<Build> combined = new ArrayList<>();

        for (Build buildA : a) {
            for (Build buildB : b) {
                Build build = new Build();

                // Merge items from buildA
                if (buildA.weapon != null)     build.weapon     = buildA.weapon;
                if (buildA.helmet != null)     build.helmet     = buildA.helmet;
                if (buildA.chestplate != null) build.chestplate = buildA.chestplate;
                if (buildA.leggings != null)   build.leggings   = buildA.leggings;
                if (buildA.boots != null)      build.boots      = buildA.boots;
                if (buildA.ring1 != null)      build.ring1      = buildA.ring1;
                if (buildA.ring2 != null)      build.ring2      = buildA.ring2;
                if (buildA.bracelet != null)   build.bracelet   = buildA.bracelet;
                if (buildA.necklace != null)   build.necklace   = buildA.necklace;

                // Merge items from buildB (overwrite only if non-null)
                if (buildB.weapon != null)     build.weapon     = buildB.weapon;
                if (buildB.helmet != null)     build.helmet     = buildB.helmet;
                if (buildB.chestplate != null) build.chestplate = buildB.chestplate;
                if (buildB.leggings != null)   build.leggings   = buildB.leggings;
                if (buildB.boots != null)      build.boots      = buildB.boots;
                if (buildB.ring1 != null)      build.ring1      = buildB.ring1;
                if (buildB.ring2 != null)      build.ring2      = buildB.ring2;
                if (buildB.bracelet != null)   build.bracelet   = buildB.bracelet;
                if (buildB.necklace != null)   build.necklace   = buildB.necklace;

                combined.add(build);
            }
        }

        return combined;
    }


    private static List<Build> expand(List<Build> current, Set<WynnItem> items, BiConsumer<Build, WynnItem> setter) {
        List<Build> expanded = new ArrayList<>();
        for (Build build : current) {
            for (WynnItem item : items) {
                Build copy = new Build(build);
                setter.accept(copy, item);
                expanded.add(copy);
            }
        }
        return expanded;
    }

    private static List<Build> prune(List<Build> builds, ValueFunction valueFunc, int perItem) {
        // Assign manual skill points first
        builds.forEach(Build::calculateManualSkillPoints);

        return builds.stream()
                .sorted(Comparator.comparingDouble(valueFunc::getValue).reversed())
                .limit(perItem)
                .toList();
    }

    private static Set<WynnItem> getTopItems(Set<WynnItem> items, ValueFunction valueFunc, int x) {
        return items.stream()
                .sorted(Comparator.comparingDouble(obj -> {
                    WynnItem item = (WynnItem) obj;
                    Build build = new Build();
                    // assign the correct slot depending on item type
                    switch (item.type) {
                        case WEAPON -> build.weapon = item;
                        case ARMOUR -> {
                            switch (item.armourType) {
                                case HELMET -> build.helmet = item;
                                case CHESTPLATE -> build.chestplate = item;
                                case LEGGINGS -> build.leggings = item;
                                case BOOTS -> build.boots = item;
                            }
                        }
                        case ACCESSORY -> {
                            switch (item.accessoryType) {
                                case NECKLACE -> build.necklace = item;
                                case BRACELET -> build.bracelet = item;
                                case RING -> build.ring1 = item;
                            }
                        }
                    }
                    return valueFunc.getValue(build);
                }).reversed())
                .limit(x)
                .collect(Collectors.toCollection(LinkedHashSet::new)); // preserves order
    }



    public static double getEhpValue(Build build) {
        // If total required points exceeds 225 (200 + extra for later items)
        if (build.manualAssigned.totalPositive() > 250) { // TODO pass this from sonewhere
            return 0;
        } else return build.calculateEhp();
    }


    public static void populateDatabases(){
        itemDatabase = ApiUtils.getItemDatabase();
        ApiUtils.printReport();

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
            Function<WynnItem, ?> mapper) {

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
top ring combinations shoul ingore two of the same eg ring1 & ring2 is the same as ring2 & ring1
asyncg generate ebuild
powders on weapon
check for update button

select spell dmg types
reset build params
factor in ability tree (test)
use crafteds
assume consumable use
wynnbuilder support
area in bottom left that shows the currently generating builds and then you can click them once there done to show them in output pane
 */