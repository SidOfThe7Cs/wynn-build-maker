package sidly.build_maker;

import sidly.build_maker.UI.Parameter;
import sidly.build_maker.UI.ParameterSubOption;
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

        Build justFatal = new Build();
        justFatal.setWeapon(itemDatabase.get("Fatal"));

        Build testBuild = new Build();
        testBuild.setWeapon(itemDatabase.get("Fatal"));
        testBuild.setHelmet(itemDatabase.get("Brainwash"));
        testBuild.setChestplate(itemDatabase.get("Etiolation"));
        testBuild.setLeggings(itemDatabase.get("Runebound Chains"));
        testBuild.setBoots(itemDatabase.get("Slayer"));
        testBuild.setRing1(itemDatabase.get("Photon"));
        testBuild.setRing2(itemDatabase.get("Diamond Static Ring"));
        testBuild.setBracelet(itemDatabase.get("Binding Brace"));
        testBuild.setNecklace(itemDatabase.get("Necklace of a Thousand Storms"));

        Build testBuild2 = new Build();
        testBuild2.setWeapon(itemDatabase.get("Fatal"));
        testBuild2.setHelmet(itemDatabase.get("Brocach"));
        testBuild2.setChestplate(itemDatabase.get("Bete Noire"));
        testBuild2.setLeggings(itemDatabase.get("Substratum"));
        testBuild2.setBoots(itemDatabase.get("Warchief"));
        testBuild2.setRing1(itemDatabase.get("Diminished"));
        testBuild2.setRing2(itemDatabase.get("Diamond Fiber Ring"));
        testBuild2.setBracelet(itemDatabase.get("Vortex Bracer"));
        testBuild2.setNecklace(itemDatabase.get("Hinterlands"));

        BuildParameter testParam = new BuildParameter(Parameter.SPELL_DAMAGE, ParameterSubOption.MAXIMIZE_PERCENT, 100);
        BuildParameterList testParamList = new BuildParameterList(List.of(testParam));
        BuildInfo testBi = new BuildInfo.Builder()
                .abilityDamageTypes(new DamageTypes(330,70,0,0,0,0))
                .addBuild(justFatal)
                .perItem(200)
                .outputQuantity(3)
                .guildTome(true)
                .valueFunc(testParamList.getValueFunction())
                .build();

        /*
        testBuild.calculateManualSkillPoints(testBi);
        testBi.getValue(testBuild);
        System.out.println("testBuilds value: " + testBuild.value + " link " + testBuild.getWynnbuilderLink());


        testBuild2.calculateManualSkillPoints(testBi);
        testBi.getValue(testBuild2);
        System.out.println("testBuild2s value: " + testBuild2.value + " link " + testBuild2.getWynnbuilderLink());

         */

        //testBi.getValue(weaponTest);
        //System.out.println("Fierce Thunder value: " + weaponTest.value + " link " + weaponTest.getWynnbuilderLink());

    }

    public static BuildList generateBuild(BuildInfo bI) {
        List<Pair<Set<WynnItem>, BiConsumer<Build, WynnItem>>> allItemSetters = new ArrayList<>();
        allItemSetters.add(new Pair<>(getTopItems(itemsByType.get(ItemType.WEAPON), bI), Build::setWeapon));
        allItemSetters.add(new Pair<>(getTopItems(armourBySubType.get(ArmourType.BOOTS), bI), Build::setBoots));
        allItemSetters.add(new Pair<>(getTopItems(armourBySubType.get(ArmourType.LEGGINGS), bI), Build::setLeggings));
        allItemSetters.add(new Pair<>(getTopItems(armourBySubType.get(ArmourType.CHESTPLATE), bI), Build::setChestplate));
        allItemSetters.add(new Pair<>(getTopItems(armourBySubType.get(ArmourType.HELMET), bI), Build::setHelmet));
        allItemSetters.add(new Pair<>(getTopItems(accessoriesBySubType.get(AccessoryType.NECKLACE), bI), Build::setNecklace));
        allItemSetters.add(new Pair<>(getTopItems(accessoriesBySubType.get(AccessoryType.BRACELET), bI), Build::setBracelet));
        allItemSetters.add(new Pair<>(getTopItems(accessoriesBySubType.get(AccessoryType.RING), bI), Build::setRing2));
        allItemSetters.add(new Pair<>(getTopItems(accessoriesBySubType.get(AccessoryType.RING), bI), Build::setRing1));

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

        System.out.println("starting " + bI.getAbilityDamageTypes()); // TODO
        BuildList buildList = new BuildList(new ArrayList<>(List.of(bI.getBuild())));

        return buildList.expendAndPruneAllAsync(bI, allItemSetters, getters).join();

    }

    private static Set<WynnItem> getTopItems(Set<WynnItem> items, BuildInfo bI) {
        return items.stream()
                .sorted(Comparator.comparingDouble(obj -> {
                    WynnItem item = (WynnItem) obj;
                    Build build = new Build(bI.getBuild());
                    // assign the correct slot depending on item type
                    switch (item.type) {
                        case WEAPON -> build.setWeapon(item);
                        case ARMOUR -> {
                            switch (item.armourType) {
                                case HELMET -> build.setHelmet(item);
                                case CHESTPLATE -> build.setChestplate(item);
                                case LEGGINGS -> build.setLeggings(item);
                                case BOOTS -> build.setBoots(item);
                            }
                        }
                        case ACCESSORY -> {
                            switch (item.accessoryType) {
                                case NECKLACE -> build.setNecklace(item);
                                case BRACELET -> build.setBracelet(item);
                                case RING -> build.setRing1(item);
                            }
                        }
                    }
                    return bI.getValue(build);
                }).reversed())
                .limit(bI.getPerItem())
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
test values for build you know to check if spell dmg calc is right
make sure cant go above 150 skill points
test ehp build again
optimize solveEquipOrder
dont assign randomly if everything useful is at 100 just leave unassigned
top ring combinations shoul ingore two of the same eg ring1 & ring2 is the same as ring2 & ring1, Override .equals for Build class (and count first the different rings) and filter out duplicates before each prune
progress should be a string in buildinfo
illegal comninations https://github.com/WynnBuilderTools/WynnBuilderTools?tab=readme-ov-file

after its builds run 8 threads and check each singel item if thres a better one
maybe even each pair (test how long this takes after optimizing skill points)

add to print in bottom left box everything added
assume consumable use
use min value (from build parameters check if meets min)
For level req i need to filter out before getting topItems and add maxskill point function in buildinfo
Allow mythic option

Probably gonna have to create a new type of TARGET so it doesnt fail to find builds with mins
Maybe even remove MAXIMIZE and just max it so if theres only one target it maximizes
Make it so exatly one is maximized

add healing as a parameter
Mana parameter with -cost reductions and mr and ms and intelligence
powders on weapon
Item banlist
store value associated with build fro reuse?
List ingredients and there drop data
manipulate size of gui to always fit area or add multiple tabs

add a brute force option

check for update on launch
add ability tree support (import from wynnbuild) requires much version controlling :(
 */