package sidly.build_maker;

import sidly.build_maker.UI.Parameter;
import sidly.build_maker.UI.ParameterSubOption;
import sidly.build_maker.UI.ScreenCreator;
import sidly.build_maker.build.*;
import sidly.build_maker.crafteds.Crafter;
import sidly.build_maker.enums.CraftableType;
import sidly.build_maker.enums.Identification;
import sidly.build_maker.enums.ItemType;
import sidly.build_maker.enums.Rarity;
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

    public static void main(String[] args) {

        populateDatabases();
        Crafter.test();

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

        BuildParameter testParam = new BuildParameter(Parameter.SPELL_DAMAGE, ParameterSubOption.MAXIMIZE, 6000);
        BuildParameter testParam2 = new BuildParameter(Parameter.IDENTIFICATION, Identification.WALK_SPEED, ParameterSubOption.MINIMUM_VALUE, 2);
        BuildParameterList testParamList = new BuildParameterList(List.of(testParam, testParam2));
        BuildInfo testBi = new BuildInfo.Builder()
                .abilityDamageTypes(new DamageTypes(90,0,10,10,0,10))
                .addBuild(justMonster)
                .perItem(200)
                .outputQuantity(3)
                .guildTome(true)
                .paramList(testParamList)
                .build();

        Crafter.craftTopItems(testBi, CraftableType.LEGGINGS);

        /*
        // Run the actual build optimization
        testBi.setProgressCallback(System.out::println); // Set progress callback
        BuildList result = generateBuild(testBi);
        System.out.println("\n=== GENERATED BUILD RESULTS ===");
        System.out.println(result);
        
        if (!result.getBuilds().isEmpty()) {
            Build bestBuild = result.getBuilds().getFirst();
            System.out.println("Best build link: " + bestBuild.getWynnbuilderLink());
            System.out.println("Best build value: " + bestBuild.value);
        }

         */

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

    private static Set<WynnItem> getTopItems(Set<WynnItem> allItems, BuildInfo bI) {

        Set<WynnItem> items = allItems.stream()
                .filter(item -> item.requirements.level <= bI.getLevel())
                .filter(wynnItem -> !wynnItem.rarity.equals(Rarity.MYTHIC) || bI.isAllowMythics())
                .collect(Collectors.toSet());

        BuildParameter maxParam = bI.getParamList().getMax();
        List<BuildParameter> mins = bI.getParamList().getMins();

        int itemsPerCategory = Math.max(10, bI.getPerItem() / 3); // Ensure we get diverse items
        
        // Category 1: Pure max value items (even if they hurt requirements)
        List<WynnItem> maxValueItems = items.stream()
                .sorted((a, b) -> {
                    double aValue = getItemContribution(a, maxParam, bI);
                    double bValue = getItemContribution(b, maxParam, bI);
                    return Double.compare(bValue, aValue); // Descending
                })
                .limit(itemsPerCategory)
                .toList();
        Set<WynnItem> topItems = new HashSet<>(maxValueItems);
        
        // Category 2: Items that excel at each minimum requirement
        for (BuildParameter minParam : mins) {
            List<WynnItem> minItems = items.stream()
                    .sorted((a, b) -> {
                        double aValue = getItemContribution(a, minParam, bI);
                        double bValue = getItemContribution(b, minParam, bI);
                        return Double.compare(bValue, aValue); // Descending
                    })
                    .limit(itemsPerCategory)
                    .toList();
            topItems.addAll(minItems);
        }
        
        // Category 3: Balanced items (good at both max value and requirements)
        List<WynnItem> balancedItems = items.stream()
                .sorted((a, b) -> {
                    Build buildA = new Build(bI.getBuild()).addItem(a);
                    Build buildB = new Build(bI.getBuild()).addItem(b);
                    double valueA = bI.getValue(buildA);
                    double valueB = bI.getValue(buildB);
                    return Double.compare(valueB, valueA); // Descending
                })
                .limit(itemsPerCategory)
                .toList();
        topItems.addAll(balancedItems);

        return topItems;
    }
    
    /**
     * Filter items considering both requirement contributions and max value potential
     */
    private static Set<WynnItem> filterItemsForRequirements(Set<WynnItem> items, BuildInfo bI) {
        List<BuildParameter> mins = bI.getParamList().getMins();
        if (mins.isEmpty()) {
            return items; // No minimums to worry about
        }
        
        Set<WynnItem> contributingItems = new HashSet<>();
        BuildParameter maxParam = bI.getParamList().getMax();
        
        for (WynnItem item : items) {
            boolean shouldInclude = false;
            
            // Calculate max value contribution
            double maxValueContribution = getItemContribution(item, maxParam, bI);
            
            // Calculate requirement contribution score
            double reqScore = 0.0;
            for (BuildParameter minParam : mins) {
                double contribution = getItemContribution(item, minParam, bI);
                double normalizedContrib = contribution / minParam.value; // How much of requirement this item provides
                reqScore += normalizedContrib;
            }
            reqScore /= mins.size(); // Average contribution across all requirements
            
            // More aggressive inclusion criteria - prioritize max value heavily
            // 1. Keep items with high max value regardless of requirement contributions
            // 2. Keep items that contribute to requirements
            // 3. Be very generous with thresholds since requirements might be impossible
            
            if (maxValueContribution > 0) { // Has positive max value
                if (reqScore >= -0.1) { // Very lenient - even slightly negative req contributions OK
                    shouldInclude = true; // Good for max value with decent requirements
                } else if (maxValueContribution > maxParam.value * 0.08) {
                    shouldInclude = true; // Lower threshold - keep more high-value items
                }
            } else if (reqScore >= 0.05) {
                shouldInclude = true; // Good for requirements even with no max value
            }
            
            if (shouldInclude) {
                contributingItems.add(item);
            }
        }
        
        System.out.println("Filtered items from " + items.size() + " to " + contributingItems.size() + " (balancing max value + requirements)");
        return contributingItems;
    }
    
    /**
     * Calculate how much an item contributes to a specific minimum requirement
     */
    private static double getItemContribution(WynnItem item, BuildParameter minParam, BuildInfo bI) {
        Build testBuild = new Build();
        testBuild = testBuild.addItem(item);
        return minParam.getValue(testBuild, bI);
    }

    public static void populateDatabases(){
        itemDatabase = ApiUtils.getItemDatabase();
        Crafter.updateDatabase(itemDatabase);
        Encoder.fetchItemIdsFromGithub();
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
    
    /**
     * Debug method to compare items and understand selection logic
     */
    public static void compareItems(String[] generatedBuildItems, String[] goodBuildItems, BuildInfo bI) {
        System.out.println("\n=== ITEM COMPARISON DEBUG ===");
        
        BuildParameter maxParam = bI.getParamList().getMax();
        System.out.println("Maximizing parameter: " + maxParam.parameter + " (target: " + maxParam.value + ")");
        
        System.out.println("\nMinimum requirements:");
        for (BuildParameter minParam : bI.getParamList().getMins()) {
            System.out.println("  " + minParam.parameter + 
                (minParam.identification != null ? " (" + minParam.identification + ")" : "") + 
                ": >= " + minParam.value);
        }
        
        System.out.println("\n--- GENERATED BUILD ITEMS ---");
        analyzeItemSet(generatedBuildItems, bI, maxParam);
        
        System.out.println("\n--- GOOD BUILD ITEMS ---");
        analyzeItemSet(goodBuildItems, bI, maxParam);
    }
    
    private static void analyzeItemSet(String[] itemNames, BuildInfo bI, BuildParameter maxParam) {
        Build build = new Build();
        for (String itemName : itemNames) {
            if (itemName != null && !itemName.isEmpty()) {
                WynnItem item = itemDatabase.get(itemName);
                if (item != null) {
                    build = build.addItem(item);
                    
                    // Show individual item contributions
                    Build singleItemBuild = new Build().addItem(item);
                    double maxContrib = getItemContribution(item, maxParam, bI);
                    
                    System.out.printf("  %s: maxValue=%.1f", itemName, maxContrib);
                    
                    // Show requirement contributions
                    for (BuildParameter minParam : bI.getParamList().getMins()) {
                        double minContrib = getItemContribution(item, minParam, bI);
                        System.out.printf(", %s=%.1f", 
                            minParam.identification != null ? minParam.identification.name() : minParam.parameter.name(),
                            minContrib);
                    }
                    System.out.println();
                }
            }
        }
        
        // Show total build stats
        build.calculateManualSkillPoints(bI);
        double totalMaxValue = maxParam.getValue(build, bI);
        System.out.printf("\nTOTAL BUILD: maxValue=%.1f", totalMaxValue);
        
        for (BuildParameter minParam : bI.getParamList().getMins()) {
            double totalMinValue = minParam.getValue(build, bI);
            String status = totalMinValue >= minParam.value ? "✓" : "✗";
            System.out.printf(", %s=%.1f %s", 
                minParam.identification != null ? minParam.identification.name() : minParam.parameter.name(),
                totalMinValue, status);
        }
        System.out.println("\n");
    }

}

/*
TODO
also check if the RAW_SKILLPOINT param we add gets bonus point that arnt real o rnot
need a way to force cancel
color output
powders on weapon

skill point reqs are not the same as wynncraft (test) https://wynnbuilder.github.io/crafter/#4OaSOWnegegegmc81

add crafteds (including wynnbuilder support with hasH)
duracbility min param
add healing as a parameter
Mana parameter with -cost reductions and mr and ms and intelligence (-cost reductions should be a selector for what spell number your using that tells you what that spell is for each class)
Item banlist
add a param for default id percent

current builder doesn really work with main attack damage because it filters out to only items with attack speed i think

List ingredients and there drop data
not sure if secondary combines are async
manipulate size of gui to always fit area or add multiple tabs
add to print in bottom left box everything added
async getTopItems if i feel like it (also recall it on secondary attemps except dont actually)

assume consumable use
check for update on launch
add ability tree support (import from wynnbuild) requires much version controlling :(
 */