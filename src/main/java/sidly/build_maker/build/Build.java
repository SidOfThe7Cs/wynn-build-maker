package sidly.build_maker.build;

import sidly.build_maker.UI.ParameterSubOption;
import sidly.build_maker.WynnItem;
import sidly.build_maker.enums.Identification;
import sidly.build_maker.enums.StatType;
import sidly.build_maker.wynnBuilder.Encoder;

import java.util.*;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.stream.Stream;

public class Build {
    private WynnItem weapon = null;
    private WynnItem boots = null;
    private WynnItem leggings = null;
    private WynnItem chestplate = null;
    private WynnItem helmet = null;
    private WynnItem necklace = null;
    private WynnItem bracelet = null;
    private WynnItem ring2 = null;
    private WynnItem ring1 = null;
    private SkillPoints manualAssigned = new SkillPoints();
    private int level; // this is only updated at the end when displaying

    public double value = -2;
    private SkillPoints spReqs = null;
    private List<WynnItem> allItems = null;

    public Build setNullSlot(WynnItem item) {
        Build build = new Build(this);
        if (build.ring1 == null) build.ring1 = item;
        else if (build.ring2 == null) build.ring2 = item;
        else if (build.bracelet == null) build.bracelet = item;
        else if (build.necklace == null) build.necklace = item;
        else if (build.helmet == null) build.helmet = item;
        else if (build.chestplate == null) build.chestplate = item;
        else if (build.leggings == null) build.leggings = item;
        else if (build.boots == null) build.boots = item;

        return build;
    }

    public int getLevel() {
        return level;
    }

    public void setLevel(int level) {
        this.level = level;
    }

    public SkillPoints getManualAssigned() {
        return manualAssigned;
    }

    public void setManualAssigned(SkillPoints manualAssigned) {
        this.manualAssigned = manualAssigned;
    }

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

    public void setWeapon(WynnItem weapon) {
        this.weapon = weapon;
        buildChanged();
    }

    public void setBoots(WynnItem boots) {
        this.boots = boots;
        buildChanged();
    }

    public void setChestplate(WynnItem chestplate) {
        this.chestplate = chestplate;
        buildChanged();
    }

    public void setLeggings(WynnItem leggings) {
        this.leggings = leggings;
        buildChanged();
    }

    public void setHelmet(WynnItem helmet) {
        this.helmet = helmet;
        buildChanged();
    }

    public void setNecklace(WynnItem necklace) {
        this.necklace = necklace;
        buildChanged();
    }

    public void setRing2(WynnItem ring2) {
        this.ring2 = ring2;
        buildChanged();
    }

    public void setBracelet(WynnItem bracelet) {
        this.bracelet = bracelet;
        buildChanged();
    }

    public void setRing1(WynnItem ring1) {
        this.ring1 = ring1;
        buildChanged();
    }

    private void buildChanged(){
        value = -2;
        spReqs = null;
        allItems = null;
    }

    public Build() {
    }

    public Build(WynnItem weapon) {
        this.weapon = weapon;
    }

    public Build(Build other) {
        this.weapon = other.weapon;
        this.boots = other.boots;
        this.leggings = other.leggings;
        this.chestplate = other.chestplate;
        this.helmet = other.helmet;
        this.necklace = other.necklace;
        this.bracelet = other.bracelet;
        this.ring1 = other.ring1;
        this.ring2 = other.ring2;
        this.manualAssigned = new SkillPoints(other.manualAssigned);
        this.level = other.level;
    }

    //TODO may need to make this check if null
    public Build addItem(WynnItem item) {
        Build build = new Build(this);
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
        return build;
    }

    public List<WynnItem> getAllItems() {
        if (allItems != null) return allItems;
        List<WynnItem> items = Stream.of(weapon, helmet, chestplate, leggings, boots, ring1, ring2, bracelet, necklace)
                .filter(Objects::nonNull)
                .toList();
        allItems = items;
        return items;
    }

    public int getIdentification(Identification id) {
        int total = 0;
        List<WynnItem> allItems = getAllItems();
        for (WynnItem item : allItems) {
            total += item.getIdentification(id).getIdPercent(100);
        }
        return total;
    }

    public SkillPoints getAllSkillPoints() {
        List<WynnItem> allItems =  getAllItems();
        SkillPoints bonusSp = new SkillPoints();
        for (WynnItem item : allItems) {
            bonusSp.add(item.getBonusSkillPoints(false));
        }
        return SkillPoints.add(bonusSp, manualAssigned);
    }

    public SkillPoints getBonusSkillPoints(boolean onlyReal) {
        List<WynnItem> allItems =  getAllItems();
        SkillPoints bonusSp = new SkillPoints();
        for (WynnItem item : allItems) {
            bonusSp.add(item.getBonusSkillPoints(onlyReal));
        }
        return bonusSp;
    }

    public SkillPoints getSkillPointReqs() {
        if (spReqs != null) return spReqs;
        List<WynnItem> items = getAllItems();
        SkillPoints toAssign = new SkillPoints();
        SkillPoints bonus = new SkillPoints();

        // add the bonus's from items that do not require that stat
        for (WynnItem item : items) {
            SkillPoints reqs = item.getSkillPointReqs();

            for (StatType stat : StatType.values()) {
                int req = reqs.get(stat);
                int give = item.getBonusSkillPoints(true).get(stat);

                if (give > 0 && req == 0) {
                    bonus.add(new SkillPoints(stat, give));
                }
                if (give < 0) bonus.add(new SkillPoints(stat, give)); // negatives get ignored later so just do it here
            }
        }

        for (StatType stat : StatType.values()) {
            // sort items by this stat's requirement ASCENDING
            List<WynnItem> sorted = new ArrayList<>(items);
            sorted.sort(Comparator.comparingInt(a -> a.getSkillPointReqs().get(stat)));

            int currentReq = -1;
            List<WynnItem> sameReqGroup = new ArrayList<>();

            for (WynnItem item : sorted) {
                int req = item.getSkillPointReqs().get(stat);
                if (req <= 0) continue;

                if (req != currentReq && !sameReqGroup.isEmpty()) {
                    // process the previous group
                    SkillPoints neededReq = new SkillPoints(stat, currentReq);
                    SkillPoints alreadyAssigned = new SkillPoints(stat, toAssign.get(stat));
                    SkillPoints alreadyCoveredByBonus = new SkillPoints(stat, bonus.get(stat));

                    SkillPoints totalCovered = SkillPoints.add(alreadyAssigned, alreadyCoveredByBonus);
                    SkillPoints delta = SkillPoints.subtract(neededReq, totalCovered).clampMin(0);

                    toAssign.add(delta);

                    // now apply all bonuses from that group
                    for (WynnItem gItem : sameReqGroup) {
                        bonus.add(new SkillPoints(stat, gItem.getBonusSkillPoints(true).get(stat)));
                    }

                    sameReqGroup.clear();
                }

                currentReq = req;
                sameReqGroup.add(item);
            }

            // process the last group
            if (!sameReqGroup.isEmpty()) {
                SkillPoints neededReq = new SkillPoints(stat, currentReq);
                SkillPoints alreadyAssigned = new SkillPoints(stat, toAssign.get(stat));
                SkillPoints alreadyCoveredByBonus = new SkillPoints(stat, bonus.get(stat));

                SkillPoints totalCovered = SkillPoints.add(alreadyAssigned, alreadyCoveredByBonus);
                SkillPoints delta = SkillPoints.subtract(neededReq, totalCovered).clampMin(0);

                toAssign.add(delta);

                for (WynnItem gItem : sameReqGroup) {
                    bonus.add(new SkillPoints(stat, gItem.getBonusSkillPoints(true).get(stat)));
                }
            }
        }
        spReqs = toAssign;
        return toAssign;

        /*
        --- this implementation fails in times like if 2 items both require 80 str and give 20str it will be 20 to low ---
        (also it does know when an item has a req of 0 it means no req, it tries to raise all to 0)

        List<WynnItem> keyItems = new ArrayList<>();
        for (StatType stat : StatType.values()) {
            // sort items by this stat's requirement descending
            List<WynnItem> sorted = new ArrayList<>(items);
            sorted.sort((a, b) -> Integer.compare(
                    b.getSkillPointReqs().get(stat),
                    a.getSkillPointReqs().get(stat)
            ));

            int currentMax = -1;
            for (WynnItem item : sorted) {
                int req = item.getSkillPointReqs().get(stat);
                if (req <= 0) continue; // skip items with no requirement in this stat

                if (currentMax == -1) {
                    // always take the top requirement item
                    keyItems.add(item);
                    currentMax = req;
                } else {
                    // only add if its requirment + bonus is more than the highest req in the build
                    // if its less this means that we can equip that item and count its points toward itself because we will need to assign that many points anyway
                    if (req + item.getBonusSkillPoints(true).get(stat) > currentMax) {
                        keyItems.add(item);
                        currentMax = req; // update max
                    }
                }
            }
        }

        SkillPoints manuallyAssigned = new SkillPoints();
        List<WynnItem> equipped = new ArrayList<>(items); // create mutable list
        equipped.removeAll(keyItems);                      // remove key items

        SkillPoints totalReqs = new SkillPoints();
        SkillPoints totalBonus = new SkillPoints();
        for (WynnItem item : equipped) {
            totalReqs = SkillPoints.max(totalReqs, item.getSkillPointReqs());
            totalBonus.add(item.getBonusSkillPoints(true));
        }
        SkillPoints diff = SkillPoints.subtract(totalReqs, totalBonus).clampMin(0);
        manuallyAssigned.add(diff);



        System.out.println(keyItems);
        List<String> bestOrder = new ArrayList<>();
        SkillPoints finalSp = solveEquipOrder(keyItems, manuallyAssigned, SkillPoints.add(totalBonus, manuallyAssigned), new ArrayList<>(), bestOrder);
        System.out.println(finalSp + " final sp from optimized function");
        spReqs = finalSp;
        return finalSp;

         */
    }


    public SkillPoints getSkillPointReqsBruteForce() {
        //--- this implementation is flawless afaik, but it's slow as balls ---
        if (spReqs != null) return spReqs;
        List<String> bestOrder = new ArrayList<>();
        SkillPoints sp = solveEquipOrder(
                getAllItems(),
                new SkillPoints(), // manualAssigned so far
                new SkillPoints(), // totalSp = manualAssigned + bonuses so far
                new ArrayList<>(), // current order path
                bestOrder          // will be filled with best path
        );

        //System.out.println("Best equip order with manual assignment:");
        //for (String s : bestOrder) System.out.println(s);
        //System.out.println(sp + " final determined");

        spReqs = sp;
        return sp;
    }

    /**
     * remaining: items still to consider
     * manualAssigned: manual points assigned so far (per-stat)
     * totalSp: manualAssigned + bonuses from equipped items so far
     * currentOrder: path so far (strings)
     * resultOrder: out parameter - the best order for this call (filled on return)
     * <p>
     * returns: minimal manualAssigned SkillPoints needed to equip all items from `remaining`
     * and fills resultOrder with the equip order (strings) for that minimal assignment.
     */
    private SkillPoints solveEquipOrder(
            List<WynnItem> remaining,
            SkillPoints manualAssigned,
            SkillPoints totalSp,
            List<String> currentOrder,
            List<String> resultOrder
    ) {
        // Make local mutable copies of lists (don't mutate caller lists)
        List<WynnItem> newRemaining = new ArrayList<>(remaining);
        List<String> newOrder = new ArrayList<>(currentOrder);

        boolean equippedSomething = false;

        // Auto-equip any items already satisfied by totalSp (manual+bonuses)
        for (Iterator<WynnItem> it = newRemaining.iterator(); it.hasNext();) {
            WynnItem item = it.next();
            if (totalSp.meets(item.getSkillPointReqs())) {
                // Add item's bonus to totalSp (note: totalSp is a local variable)
                totalSp = SkillPoints.add(totalSp, item.getBonusSkillPoints(true));
                it.remove();
                equippedSomething = true;
                newOrder.add(item.name + " -> manualAssigned so far: " + manualAssigned);
            }
        }

        // If something got equipped, keep resolving (no new manual assigned yet)
        if (equippedSomething) {
            return solveEquipOrder(newRemaining, manualAssigned.copy(), totalSp.copy(), newOrder, resultOrder);
        }

        // If nothing left, we've got a full equip order — return manualAssigned and the order
        if (newRemaining.isEmpty()) {
            resultOrder.clear();
            resultOrder.addAll(newOrder);
            return manualAssigned.copy();
        }

        SkillPoints bestManual = null;
        List<String> bestOrderLocal = new ArrayList<>();

        // Branch on forcing each locked item next
        for (WynnItem item : newRemaining) {
            // compute per-stat delta needed to satisfy this item's requirements given current totalSp
            SkillPoints req = item.getSkillPointReqs();
            int needStr = req.strength > 0 ? Math.max(0, req.strength - totalSp.strength) : 0;
            int needDex = req.dexterity > 0 ? Math.max(0, req.dexterity - totalSp.dexterity) : 0;
            int needInt = req.intelligence > 0 ? Math.max(0, req.intelligence - totalSp.intelligence) : 0;
            int needDef = req.defence > 0 ? Math.max(0, req.defence - totalSp.defence) : 0;
            int needAgi = req.agility > 0 ? Math.max(0, req.agility - totalSp.agility) : 0;
            SkillPoints needed = new SkillPoints(needStr, needDex, needInt, needDef, needAgi);


            // newManual = manualAssigned + needed (only the delta is added)
            SkillPoints newManual = SkillPoints.add(manualAssigned, needed);

            // newTotal = totalSp + needed (now we have enough to equip the item)
            SkillPoints newTotal = SkillPoints.add(totalSp, needed);

            // equip the item: add its bonus to totalSp for future items
            newTotal = SkillPoints.add(newTotal, item.getBonusSkillPoints(true));

            // prepare next-remaining list and branch order
            List<WynnItem> remainingAfter = new ArrayList<>(newRemaining);
            remainingAfter.remove(item);

            List<String> branchOrder = new ArrayList<>(newOrder);
            branchOrder.add(item.name + " -> manualAssigned so far: " + newManual);

            // recursively solve branch, collecting its best order into branchResult
            List<String> branchResult = new ArrayList<>();
            SkillPoints candidateManual = solveEquipOrder(remainingAfter, newManual, newTotal, branchOrder, branchResult);

            // candidateManual should never be null, but guard just in case
            if (candidateManual == null) continue;

            if (bestManual == null || candidateManual.isBetterThan(bestManual)) {
                bestManual = candidateManual;
                bestOrderLocal = branchResult;
            }
        }

        // propagate the best path up
        if (bestManual != null) {
            resultOrder.clear();
            resultOrder.addAll(bestOrderLocal);
        }
        return bestManual;
    }


    public boolean meetsRequirements(BuildInfo bI) {

        SkillPoints reqs = getSkillPointReqs();
        int pointsNeeded = reqs.totalPositive();
        if (pointsNeeded > bI.getMaxSp() || containsIllegalCombination()) return false;

        for (BuildParameter param : bI.getParamList().getBuildParameters()) {
            if (param.subOption == ParameterSubOption.MINIMUM_VALUE) {
                double value = param.getValue(this, bI);
                if (value < param.value) return false;
            }
        }

        return true;

    }

    public boolean containsIllegalCombination() {
        List<String> itemNames = getAllItems().stream().map(wynnItem -> wynnItem.name).toList();
        return IllegalCombinations.containsIllegalCombination(itemNames);
    }

    public double calculateEhp() {
        int totalHealth = 5;

        boolean assumeConsu = false; // TODO get from bI
        SkillPoints totalSp = assumeConsu ? SkillPoints.add(getAllSkillPoints(), new SkillPoints(30, 36, 24, 30, 30)) : getAllSkillPoints();
        for (WynnItem item : getAllItems()) totalHealth += item.getHealth();

        double dmgReduction = totalSp.getDamageReduction();
        double dodgeChance = totalSp.getDodgeChance();

        double dmgReductionFactor = 1 - dmgReduction / 100.0;
        double dodgeChanceFraction = dodgeChance / 100.0;
        double dodgeMitigation = 0.9;

        return totalHealth / (
                (1 - dodgeChanceFraction) * dmgReductionFactor +
                        dodgeChanceFraction * (1 - dodgeMitigation)
        );
    }

    public void calculateManualSkillPoints(BuildInfo bI) {
        SkillPoints reqs = getSkillPointReqs();
        SkillPoints bonus = getBonusSkillPoints(false); // only used to check if above 150

        int remainingTotal = bI.getMaxSp();

        // Step 1: assign required points, clamped to 100 per stat
        int strength = Math.min(reqs.strength, 100);
        remainingTotal -= strength;
        int dexterity = Math.min(reqs.dexterity, Math.min(100, remainingTotal));
        remainingTotal -= dexterity;
        int intelligence = Math.min(reqs.intelligence, Math.min(100, remainingTotal));
        remainingTotal -= intelligence;
        int defence = Math.min(reqs.defence, Math.min(100, remainingTotal));
        remainingTotal -= defence;
        int agility = Math.min(reqs.agility, Math.min(100, remainingTotal));
        remainingTotal -= agility;

        manualAssigned = new SkillPoints(strength, dexterity, intelligence, defence, agility);

        if (remainingTotal <= 0) {
            //System.out.println(manualAssigned + " calculated optimal skill points to be");
            return;
        }

        // Binary-like adaptive allocation for all 5 stats
        while (remainingTotal > 0) {
            int chunk = remainingTotal > 20 ? remainingTotal / 4 : remainingTotal > 5 ? 2 : 1;

            double baseValue = bI.getValue(this);

            // Compute marginal gains for each stat
            Map<String, Double> gains = new LinkedHashMap<>();
            Map<String, Integer> maxAddable = new HashMap<>();

            SkillPoints allPoints = SkillPoints.add(bonus, manualAssigned);
            if (manualAssigned.strength < 100 && allPoints.strength < 150) {
                manualAssigned.strength += 1;
                gains.put("strength", bI.getValue(this) - baseValue);
                manualAssigned.strength -= 1;
                maxAddable.put("strength", Math.min(100 - manualAssigned.strength, Math.min(remainingTotal, 150 - allPoints.strength)));
            }
            if (manualAssigned.dexterity < 100 && allPoints.dexterity < 150) {
                manualAssigned.dexterity += 1;
                gains.put("dexterity", bI.getValue(this) - baseValue);
                manualAssigned.dexterity -= 1;
                maxAddable.put("dexterity", Math.min(100 - manualAssigned.dexterity, Math.min(remainingTotal, 150 - allPoints.dexterity)));
            }
            if (manualAssigned.intelligence < 100 && allPoints.intelligence < 150) {
                manualAssigned.intelligence += 1;
                gains.put("intelligence", bI.getValue(this) - baseValue);
                manualAssigned.intelligence -= 1;
                maxAddable.put("intelligence", Math.min(100 - manualAssigned.intelligence, Math.min(remainingTotal, 150 - allPoints.intelligence)));
            }
            if (manualAssigned.defence < 100 && allPoints.defence < 150) {
                manualAssigned.defence += 1;
                gains.put("defence", bI.getValue(this) - baseValue);
                manualAssigned.defence -= 1;
                maxAddable.put("defence", Math.min(100 - manualAssigned.defence, Math.min(remainingTotal, 150 - allPoints.defence)));
            }
            if (manualAssigned.agility < 100 && allPoints.agility < 150) {
                manualAssigned.agility += 1;
                gains.put("agility", bI.getValue(this) - baseValue);
                manualAssigned.agility -= 1;
                maxAddable.put("agility", Math.min(100 - manualAssigned.agility, Math.min(remainingTotal, 150 - allPoints.agility)));
            }

            if (gains.isEmpty() || gains.values().stream().allMatch(value -> value == 0.0)) {
                break; // all stats capped
            }


            // Pick the stat with highest marginal gain
            String bestStat = gains.entrySet().stream()
                    .max(Map.Entry.comparingByValue())
                    .get()
                    .getKey();

            int toAdd = Math.min(chunk, maxAddable.get(bestStat));
            if (toAdd <= 0) break; // safety check

            switch (bestStat) {
                case "strength" -> manualAssigned.strength += toAdd;
                case "dexterity" -> manualAssigned.dexterity += toAdd;
                case "intelligence" -> manualAssigned.intelligence += toAdd;
                case "defence" -> manualAssigned.defence += toAdd;
                case "agility" -> manualAssigned.agility += toAdd;
            }

            remainingTotal -= toAdd;
        }
    }


    public DamageTypesRange getWeaponDmgTypes() {
        return new DamageTypesRange(
                getBaseDmgRange(Identification.BASE_DAMAGE),
                getBaseDmgRange(Identification.BASE_EARTH_DAMAGE),
                getBaseDmgRange(Identification.BASE_THUNDER_DAMAGE),
                getBaseDmgRange(Identification.BASE_WATER_DAMAGE),
                getBaseDmgRange(Identification.BASE_FIRE_DAMAGE),
                getBaseDmgRange(Identification.BASE_AIR_DAMAGE)
        ); // TODO include powders
    }

    public DamageTypes getElementPercents(boolean melee) {
        String mainScaling = "SPELL_DAMAGE";
        if (melee) mainScaling = "MAIN_ATTACK_DAMAGE";
        return new DamageTypes(
                getIdentification(Identification.valueOf("NEUTRAL_" + mainScaling)),

                getIdentification(Identification.EARTH_DAMAGE)
                        + getIdentification(Identification.valueOf("EARTH_" + mainScaling))
                        + getAllSkillPoints().getEarthPercentDamage(),

                getIdentification(Identification.THUNDER_DAMAGE)
                        + getIdentification(Identification.valueOf("THUNDER_" + mainScaling))
                        + getAllSkillPoints().getThunderPercentDamage(),

                getIdentification(Identification.WATER_DAMAGE)
                        + getIdentification(Identification.valueOf("WATER_" + mainScaling))
                        + getAllSkillPoints().getWaterPercentDamage(),

                getIdentification(Identification.FIRE_DAMAGE)
                        + getIdentification(Identification.valueOf("FIRE_" + mainScaling))
                        + getAllSkillPoints().getFirePercentDamage(),

                getIdentification(Identification.AIR_DAMAGE)
                        + getIdentification(Identification.valueOf("AIR_" + mainScaling))
                        + getAllSkillPoints().getAirPercentDamage()
        );
    }

    public DamageTypes getElementRaws(boolean melee) {
        String mainScaling = "SPELL_DAMAGE";
        if (melee) mainScaling = "MAIN_ATTACK_DAMAGE";
        return new DamageTypes(
                getIdentification(Identification.valueOf("RAW_NEUTRAL_" + mainScaling)),

                getIdentification(Identification.RAW_EARTH_DAMAGE)
                        + getIdentification(Identification.valueOf("RAW_EARTH_" + mainScaling)),

                getIdentification(Identification.RAW_THUNDER_DAMAGE)
                        + getIdentification(Identification.valueOf("RAW_THUNDER_" + mainScaling)),

                getIdentification(Identification.RAW_WATER_DAMAGE)
                        + getIdentification(Identification.valueOf("RAW_WATER_" + mainScaling)),

                getIdentification(Identification.RAW_FIRE_DAMAGE)
                        + getIdentification(Identification.valueOf("RAW_FIRE_" + mainScaling)),

                getIdentification(Identification.RAW_AIR_DAMAGE)
                        + getIdentification(Identification.valueOf("RAW_AIR_" + mainScaling))
        );
    }

    private Pair<Double, Double> getBaseDmgRange(Identification id) {
        WynnItem.IdentificationData data = weapon.base.get(id);
        if (data == null) return new Pair<>(0.0, 0.0);
        return new Pair<>((double) data.getIdPercent(0), (double) data.getIdPercent(100));
    }


    public static List<Build> mergeBuilds(Build a, Build b) {
        // Start with one build (copy of a)
        List<Build> results = new ArrayList<>();
        results.add(new Build(a));
        // Map slot names to getters/setters
        Map<String, BiConsumer<Build, WynnItem>> setters = Map.of(
                "weapon", (build, item) -> build.weapon = item,
                "helmet", (build, item) -> build.helmet = item,
                "chestplate", (build, item) -> build.chestplate = item,
                "leggings", (build, item) -> build.leggings = item,
                "boots", (build, item) -> build.boots = item,
                "ring1", (build, item) -> build.ring1 = item,
                "ring2", (build, item) -> build.ring2 = item,
                "bracelet", (build, item) -> build.bracelet = item,
                "necklace", (build, item) -> build.necklace = item);
        Map<String, Function<Build, WynnItem>> getters = Map.of(
                "weapon", build -> build.weapon,
                "helmet", build -> build.helmet,
                "chestplate", build -> build.chestplate,
                "leggings", build -> build.leggings,
                "boots", build -> build.boots,
                "ring1", build -> build.ring1,
                "ring2", build -> build.ring2,
                "bracelet", build -> build.bracelet,
                "necklace", build -> build.necklace);
        for (String slot : setters.keySet()) {
            WynnItem itemA = getters.get(slot).apply(a);
            WynnItem itemB = getters.get(slot).apply(b);
            if (itemA != null && itemB != null && !itemA.equals(itemB)) {
                // Conflict → duplicate current results with itemB
                List<Build> newResults = new ArrayList<>();
                for (Build existing : results) {
                    Build copy = new Build(existing);
                    setters.get(slot).accept(copy, itemB);
                    newResults.add(copy);
                }
                results.addAll(newResults);
            } else if (itemA == null && itemB != null) {
                // Only b has a value → set it
                for (Build existing : results) {
                    setters.get(slot).accept(existing, itemB);
                }
            }
        }
        // else: either only a has value or both are equal → nothing to do }
        return results;
    }

    public String getWynnbuilderLink() {
        return "https://wynnbuilder.github.io/builder/#" + Encoder.encodeBuild(this);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof Build other)) return false;

        return equalItems(this.weapon, other.weapon)
                && equalItems(this.boots, other.boots)
                && equalItems(this.leggings, other.leggings)
                && equalItems(this.chestplate, other.chestplate)
                && equalItems(this.helmet, other.helmet)
                && equalItems(this.necklace, other.necklace)
                && equalItems(this.bracelet, other.bracelet)
                && (equalItems(this.ring1, other.ring1) && equalItems(this.ring2, other.ring2))
                        || (equalItems(this.ring1, other.ring2) && equalItems(this.ring2, other.ring1));
    }

    private boolean equalItems(WynnItem a, WynnItem b) {
        if (a == b) return true; // covers both null
        if (a == null || b == null) return false;
        return a.name.equals(b.name);
    }

    @Override
    public int hashCode() {
        return Objects.hash(
                itemHash(weapon),
                itemHash(boots),
                itemHash(leggings),
                itemHash(chestplate),
                itemHash(helmet),
                itemHash(necklace),
                itemHash(bracelet),
                ringsHash(ring1, ring2) // <--- order independent
        );
    }

    private static int itemHash(WynnItem item) {
        return item == null ? 0 : Objects.hash(item.name);
    }

    private int ringsHash(WynnItem a, WynnItem b) {
        int h1 = itemHash(a);
        int h2 = itemHash(b);
        // make order irrelevant by always combining in sorted order
        return h1 <= h2 ? Objects.hash(h1, h2) : Objects.hash(h2, h1);
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();

        if (weapon != null) sb.append("Weapon: ").append(weapon.name).append("\n");
        if (helmet != null) sb.append("Helmet: ").append(helmet.name).append("\n");
        if (chestplate != null) sb.append("Chestplate: ").append(chestplate.name).append("\n");
        if (leggings != null) sb.append("Leggings: ").append(leggings.name).append("\n");
        if (boots != null) sb.append("Boots: ").append(boots.name).append("\n");
        if (ring1 != null) sb.append("Ring 1: ").append(ring1.name).append("\n");
        if (ring2 != null) sb.append("Ring 2: ").append(ring2.name).append("\n");
        if (bracelet != null) sb.append("Bracelet: ").append(bracelet.name).append("\n");
        if (necklace != null) sb.append("Necklace: ").append(necklace.name).append("\n");
        sb.append("Assign ").append(this.manualAssigned).append("\n");

        return sb.toString();
    }

    public String toStringInline() {
        StringBuilder sb = new StringBuilder();

        if (weapon != null) sb.append("Weapon: ").append(weapon.name).append(", ");
        if (helmet != null) sb.append("Helmet: ").append(helmet.name).append(", ");
        if (chestplate != null) sb.append("Chestplate: ").append(chestplate.name).append(", ");
        if (leggings != null) sb.append("Leggings: ").append(leggings.name).append(", ");
        if (boots != null) sb.append("Boots: ").append(boots.name).append(", ");
        if (ring1 != null) sb.append("Ring 1: ").append(ring1.name).append(", ");
        if (ring2 != null) sb.append("Ring 2: ").append(ring2.name).append(", ");
        if (bracelet != null) sb.append("Bracelet: ").append(bracelet.name).append(", ");
        if (necklace != null) sb.append("Necklace: ").append(necklace.name).append(", ");

        if (!sb.isEmpty()) {
            sb.setLength(sb.length() - 2); // remove last ", "
        }

        return sb.toString();
    }

}
