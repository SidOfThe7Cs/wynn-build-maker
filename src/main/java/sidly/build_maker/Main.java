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

        Build justReso = new Build();
        justReso.setWeapon(itemDatabase.get("Resonance"));

        Build justMonster = new Build();
        justMonster.setWeapon(itemDatabase.get("Monster"));

        Build testBuild = new Build();
        testBuild.setWeapon(itemDatabase.get("Monster"));
        testBuild.setHelmet(itemDatabase.get("Conflagrate"));
        testBuild.setChestplate(itemDatabase.get("Ornate Shadow Garb"));
        testBuild.setLeggings(itemDatabase.get("Flummox"));
        testBuild.setBoots(itemDatabase.get("Crusade Sabatons"));
        testBuild.setRing1(itemDatabase.get("Intensity"));
        testBuild.setRing2(itemDatabase.get("Hellion"));
        testBuild.setBracelet(itemDatabase.get("Dupliblaze"));
        testBuild.setNecklace(itemDatabase.get("Diamond Solar Necklace"));

        Build testBuild2 = new Build();
        testBuild2.setWeapon(itemDatabase.get("Monster"));
        testBuild2.setHelmet(itemDatabase.get("Brainwash"));
        testBuild2.setChestplate(itemDatabase.get("Cannonade"));
        testBuild2.setLeggings(itemDatabase.get("Flummox"));
        testBuild2.setBoots(itemDatabase.get("Crusade Sabatons"));
        testBuild2.setRing1(itemDatabase.get("Intensity"));
        testBuild2.setRing2(itemDatabase.get("Downfall"));
        testBuild2.setBracelet(itemDatabase.get("Enmity"));
        testBuild2.setNecklace(itemDatabase.get("Simulacrum"));

        Build testBuild3 = new Build();
        testBuild3.setWeapon(itemDatabase.get("Resonance"));
        //testBuild3.setHelmet(itemDatabase.get("Brocach"));
        //testBuild3.setChestplate(itemDatabase.get("Bete Noire"));
        //testBuild3.setLeggings(itemDatabase.get("Substratum"));
        //testBuild3.setBoots(itemDatabase.get("Warchief"));
        //testBuild3.setRing1(itemDatabase.get("Diminished"));
        testBuild3.setRing2(itemDatabase.get("Diamond Hydro Ring"));
        //testBuild3.setBracelet(itemDatabase.get("Vortex Bracer"));
        //testBuild3.setNecklace(itemDatabase.get("Hinterlands"));

        BuildParameter testParam = new BuildParameter(Parameter.SPELL_DAMAGE, ParameterSubOption.MAXIMIZE_PERCENT, 6000);
        BuildParameter testParam2 = new BuildParameter(Parameter.IDENTIFICATION, Identification.WALK_SPEED, ParameterSubOption.MINIMUM_VALUE, 10);
        BuildParameterList testParamList = new BuildParameterList(List.of(testParam));
        BuildInfo testBi = new BuildInfo.Builder()
                .abilityDamageTypes(new DamageTypes(90,0,10,10,0,10))
                .addBuild(justMonster)
                .perItem(200)
                .outputQuantity(3)
                .guildTome(true)
                .paramList(testParamList)
                .build();


        //System.out.println("value: " + testBi.getValue(testBuild));
        //System.out.println("value (sugvon's): " + testBi.getValue(testBuild2));

        //justReso.calculateManualSkillPoints(testBi);
        //System.out.println(justReso);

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

        //System.out.println("starting " + bI.getAbilityDamageTypes()); // TODO
        BuildList buildList = new BuildList(new ArrayList<>(List.of(bI.getBuild())));

        return buildList.expendAndPruneAllAsync(bI, allItemSetters, getters).join();

    }

    private static Set<WynnItem> getTopItems(Set<WynnItem> items, BuildInfo bI) {

        Map<Build, WynnItem> itemsAdded = new HashMap<>();
        for (WynnItem item : items) {
            Build build = new Build(bI.getBuild()).addItem(item);
            itemsAdded.put(build, item);
        }

        Set<WynnItem> topItems = new HashSet<>();

        // max values
        itemsAdded.keySet().stream()
                .sorted(Comparator.comparingDouble(bI::getValue).reversed())
                .limit(bI.getPerItem())
                .map(itemsAdded::get)
                .forEach(topItems::add);


        return topItems;
    }

    public static void populateDatabases(){
        itemDatabase = ApiUtils.getItemDatabase();
        ApiUtils.printReport();

        // loop through all items in the database
        for (Map.Entry<String, WynnItem> entry : itemDatabase.entrySet()) {
            WynnItem item = entry.getValue();
            item.name = entry.getKey();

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
test the "good" monster build to see if my spell dmg calc is the issue
the forumla needs to do something different about items with large walk speed values also check what getTopITems does
ok so we need to check the ratios of every requirment and ajust them realitive to each other not just blindly inflate them
also check if the RAW_SKILLPOINT param we add gets bonus point that arnt real o rnot

fix progress display (the first one breaks on checking final builds and the further ones should show "starting pairs 2/4 attempt-2" instead of 6/4
check what happens if min reqs are over-met
change left pane to hold objects
need a way to force cancel

maybe "non-linear" would help
after its builds run 8 threads and check each singel item if thres a better one
recheck if check for better was true
color output and have it output ehp + anything you input as a param

assume consumable use
For level req i need to filter out before getting topItems and add maxskill point function in buildinfo
Allow mythic option
async getTopItems

Probably gonna have to create a new type of TARGET so it doesnt fail to find builds with mins
Make it so exatly one is maximized

in important info mention that "dps" values like blood sorrow are not the saem as per tick
Make .max private and make a function getIdPercent(int) p
add crafteds
add healing as a parameter
Mana parameter with -cost reductions and mr and ms and intelligence
Item banlist
List ingredients and there drop data
powders on weapon

not sure if secondary combines are async
manipulate size of gui to always fit area or add multiple tabs
add to print in bottom left box everything added

check for update on launch
add ability tree support (import from wynnbuild) requires much version controlling :(
 */