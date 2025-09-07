package sidly.build_maker;

import sidly.build_maker.UI.ScreenCreator;
import sidly.build_maker.build.*;
import sidly.build_maker.enums.Identification;
import sidly.build_maker.enums.ItemType;
import sidly.build_maker.enums.sub_types.AccessoryType;
import sidly.build_maker.enums.sub_types.ArmourType;
import sidly.build_maker.enums.sub_types.WeaponType;
import sidly.build_maker.wynnBuilder.Encoder;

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
        Encoder.fetchItemIdsFromGithub();

        ScreenCreator.createMainScreen();


        Build testBuild = new Build();
        testBuild.weapon = itemDatabase.get("Absolution");
        testBuild.helmet = itemDatabase.get("Brainwash");
        testBuild.chestplate = itemDatabase.get("Soarfae");
        testBuild.leggings = itemDatabase.get("Second Wind");
        testBuild.boots = itemDatabase.get("Statue");
        testBuild.ring1 = itemDatabase.get("Diamond Solar Ring");
        testBuild.ring2 = itemDatabase.get("Diamond Solar Ring");
        testBuild.bracelet = itemDatabase.get("Diamond Solar Bracelet");
        testBuild.necklace = itemDatabase.get("Diamond Solar Necklace");
        testBuild.calculateManualSkillPoints(true);


        //BuildList builds = generateBuild(Main::getEhpValue, 200, 5, itemDatabase.get("Guardian"));
        //System.out.println(builds);


    }

    public static BuildList generateBuild(BuildInfo bI) {
        List<Pair<Set<WynnItem>, BiConsumer<Build, WynnItem>>> allItemSetters = new ArrayList<>();
        allItemSetters.add(new Pair<>(getTopItems(itemsByType.get(ItemType.WEAPON), bI.getValueFunc(), bI.getPerItem()), Build::setWeapon));
        allItemSetters.add(new Pair<>(getTopItems(armourBySubType.get(ArmourType.BOOTS), bI.getValueFunc(), bI.getPerItem()), Build::setBoots));
        allItemSetters.add(new Pair<>(getTopItems(armourBySubType.get(ArmourType.LEGGINGS), bI.getValueFunc(), bI.getPerItem()), Build::setLeggings));
        allItemSetters.add(new Pair<>(getTopItems(armourBySubType.get(ArmourType.CHESTPLATE), bI.getValueFunc(), bI.getPerItem()), Build::setChestplate));
        allItemSetters.add(new Pair<>(getTopItems(armourBySubType.get(ArmourType.HELMET), bI.getValueFunc(), bI.getPerItem()), Build::setHelmet));
        allItemSetters.add(new Pair<>(getTopItems(accessoriesBySubType.get(AccessoryType.NECKLACE), bI.getValueFunc(), bI.getPerItem()), Build::setNecklace));
        allItemSetters.add(new Pair<>(getTopItems(accessoriesBySubType.get(AccessoryType.BRACELET), bI.getValueFunc(), bI.getPerItem()), Build::setBracelet));
        allItemSetters.add(new Pair<>(getTopItems(accessoriesBySubType.get(AccessoryType.RING), bI.getValueFunc(), bI.getPerItem()), Build::setRing2));
        allItemSetters.add(new Pair<>(getTopItems(accessoriesBySubType.get(AccessoryType.RING), bI.getValueFunc(), bI.getPerItem()), Build::setRing1));

        List<Function<Build, WynnItem>> getters = new ArrayList<>();
        getters.add(Build::getWeapon);
        getters.add(Build::getBoots);
        getters.add(Build::getLeggings);
        getters.add(Build::getChestplate);
        getters.add(Build::getHelmet);
        getters.add(Build::getNecklace);
        getters.add(Build::getBracelet);
        getters.add(Build::getRing2);
        getters.add(Build::getRing1);

        BuildList buildList = new BuildList(new ArrayList<>(List.of(bI.getBuild())));
        buildList.expendAndPruneAll(bI, allItemSetters, getters);

        return buildList;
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
powders on weapon
check for update button
factor in ability tree (test)


assume consumable use
select spell dmg types
use min value

wynnbuilder support
Create 4 different starting points as different as possible so all armours are both a start and an end and then once you build has 3 or less items remain factor in min values
Override .equals for Build class (and count first the different rings) and filter out duplicates before each prune
fix progress staying at 100% way to long
Item banlist
weapons by subtype option
add healing as a parameter
illegal comninations https://github.com/WynnBuilderTools/WynnBuilderTools?tab=readme-ov-file
 */