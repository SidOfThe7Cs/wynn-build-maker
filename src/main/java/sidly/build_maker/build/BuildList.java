package sidly.build_maker.build;

import sidly.build_maker.AsyncUtils;
import sidly.build_maker.UI.BuildProgressInfo;
import sidly.build_maker.Utils;
import sidly.build_maker.WynnItem;

import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.stream.Collectors;

public class BuildList {
    private List<Build> buildList; // could probably make a set to speed up stuff

    public String timeToBuild = "";

    public static BuildList merge(BuildList listA, BuildList listB) {
        List<Build> merged = new ArrayList<>();
        for (int a = 0; a < listA.getBuilds().size(); a++) {
            for (int b = 0; b < listB.getBuilds().size(); b++) {
                List<Build> builds = Build.mergeBuilds(listA.getBuilds().get(a), listB.getBuilds().get(b));
                merged.addAll(builds);
            }
        }
        return new BuildList(merged);
    }

    public List<Build> getBuilds() {
        return this.buildList;
    }

    public BuildList(List<Build> builds) {
        this.buildList = builds;
    }


    public void expand(Set<WynnItem> items, BiConsumer<Build, WynnItem> setter) {
        buildList = buildList.stream().flatMap(build ->
                items.stream().map(item -> {
                    Build copy = new Build(build);
                    setter.accept(copy, item);
                    return copy;
                })
        ).toList();
    }

    public void prune(BuildInfo bI) {
        // stream, dedupe, sort, and limit
        buildList = buildList.stream()
                .peek(build -> build.calculateManualSkillPoints(bI))
                .sorted(Comparator.comparingDouble(bI::getValue).reversed())
                .collect(Collectors.collectingAndThen(
                        Collectors.toCollection(LinkedHashSet::new),
                        list -> list.stream()
                                .limit(bI.getPerItem())
                                .toList()
                ));
    }

    public boolean finalPrune(BuildInfo bI) {
        // === Average coverage per min param across all builds === TODO only calc when necessary
        Map<BuildParameter, Double> avgCoverageByParam = bI.minPercents.keySet().stream()
                .collect(Collectors.toMap(
                        minParam -> minParam,
                        minParam -> buildList.stream()
                                .mapToDouble(build -> {
                                    double required = minParam.value;
                                    double actual = minParam.getValue(build, bI);
                                    if (required <= 0) return 0.0;
                                    return actual / required;
                                })
                                .average() //TODO average should ignore outliers or something maybe
                                .orElse(0.0)
                ));

        // Calculate skill points and values for all builds first
        buildList.forEach(build -> {
            build.calculateManualSkillPoints(bI);
            bI.getValue(build); // This sets build.value
        });
        
        // Try to find builds that meet all requirements
        List<Build> validBuilds = buildList.stream()
                .filter(build -> build.meetsRequirements(bI))
                .sorted(Comparator.comparingDouble((Build build) -> build.value).reversed())
                .collect(Collectors.collectingAndThen(
                        Collectors.toCollection(LinkedHashSet::new),
                        list -> list.stream()
                                .limit(bI.getOutputQuantity())
                                .toList()
                ))
                .reversed();
        
        buildList = validBuilds;
        boolean shouldContinue = adjustMinPercents(bI, getBuilds(), avgCoverageByParam);
        
        // If we hit max retries or should stop, and no valid builds found, return best available
        if (!shouldContinue && buildList.isEmpty() && bI.retryCount >= BuildInfo.MAX_RETRIES) {
            System.out.println("No valid builds found after max retries. Returning best available builds.");
            
            // Get the best builds even if they don't meet all requirements
            List<Build> allBuilds = new ArrayList<>();
            buildList.forEach(build -> {
                build.calculateManualSkillPoints(bI);
                bI.getValue(build);
                allBuilds.add(build);
            });
            
            buildList = allBuilds.stream()
                    .sorted(Comparator.comparingDouble((Build build) -> build.value).reversed())
                    .limit(bI.getOutputQuantity())
                    .collect(Collectors.toList())
                    .reversed();
            
            return true; // Stop retrying
        }

        bI.attemptCount++;
        return shouldContinue;
        /*
        if (bI.bestBuilds == null && buildList.isEmpty()) {
            avgCoverageByParam.forEach((param, avg) -> System.out.println("Average coverage for " + param.parameter + param.identification + ": " + avg));

            double avgOfCoverages = avgCoverageByParam.values().stream()
                    .mapToDouble(Double::doubleValue)
                    .average()
                    .orElse(1.0);

            // Update multipliers proportionally so coverages move closer together
            avgCoverageByParam.forEach((param, avgCoverage) -> {
                double safeCoverage = Math.max(avgCoverage, 0.05);
                double oldMultiplier = bI.minPercents.getOrDefault(param, 1.0);

                // relative adjustment: ratio of global avg to this param's avg
                double adjustment = avgOfCoverages / safeCoverage;

                double newMultiplier = oldMultiplier * adjustment;

                bI.minPercents.put(param, newMultiplier);
            });


            System.out.println("newMultipliers: " + bI.minPercents);
            return false;
        } else if (bI.bestBuilds == null || (!buildList.isEmpty() && buildList.getFirst().value > bI.bestBuilds.getBuilds().getFirst().value)) {
            bI.bestBuilds = this;
            System.out.println("bestValue: " + bI.bestBuilds.getBuilds().getFirst().value);
            bI.minPercents.replaceAll((param, value) -> value * 0.9);
            return false;
        } else return true;

         */
    }

    public static boolean adjustMinPercents(
            BuildInfo bI,
            List<Build> buildList,
            Map<BuildParameter, Double> avgCoverageByParam
    ) {
        boolean noBestYet = (bI.bestBuilds == null && buildList.isEmpty());
        boolean foundBetter = (bI.bestBuilds == null
                || (!buildList.isEmpty() && buildList.getFirst().value > bI.bestBuilds.getBuilds().getFirst().value));

        // Increment retry count
        bI.retryCount++;
        
        if (noBestYet) {
            BuildProgressInfo.addAAttempt(bI.getId(), "No valid builds found (attempt " + bI.retryCount + "/" + BuildInfo.MAX_RETRIES + ")");
            
            // If we've tried too many times, give up
            if (bI.retryCount >= BuildInfo.MAX_RETRIES) {
                BuildProgressInfo.addAAttempt(bI.getId(), "Max retries reached. No builds can meet all requirements.");
                return true; // Stop searching
            }
            
            final double MIN_MULT = 0.1;
            // No max multiplier cap - let it go as high as needed
            
            // Calculate intelligent multiplier adjustments
            for (Map.Entry<BuildParameter, Double> entry : avgCoverageByParam.entrySet()) {
                BuildParameter param = entry.getKey();
                double avgCoverage = entry.getValue();
                double currentMult = bI.minPercents.getOrDefault(param, 1.0);
                
                double newMult = currentMult;
                
                if (avgCoverage < 1.0) {
                    // Calculate how much we need to increase the multiplier
                    double deficit = 1.0 - avgCoverage; // 0.0 to 1.0
                    
                    // Smart adjustment: larger deficits need exponentially more emphasis
                    // Small deficits (0.9 coverage) -> ~1.5x multiplier
                    // Medium deficits (0.5 coverage) -> ~4x multiplier  
                    // Large deficits (0.1 coverage) -> ~20x multiplier
                    double adjustmentFactor;
                    if (deficit < 0.2) {
                        adjustmentFactor = 1.0 + deficit * 2.5; // Gentle increase
                    } else if (deficit < 0.6) {
                        adjustmentFactor = 1.5 + (deficit - 0.2) * 6.25; // Moderate increase 
                    } else {
                        adjustmentFactor = 4.0 + (deficit - 0.6) * 40.0; // Aggressive increase
                    }
                    
                    newMult = currentMult * adjustmentFactor;
                    
                } else if (avgCoverage > 1.2) {
                    // Over-achieving this requirement, can reduce emphasis slightly
                    newMult = currentMult * 0.9;
                } else {
                    // Close to target, small increase for stability
                    newMult = currentMult * 1.02;
                }
                
                // Only apply minimum multiplier limit, no maximum
                newMult = Math.max(MIN_MULT, newMult);
                bI.minPercents.put(param, newMult);

                //TODO
                System.out.printf("%s%s: coverage=%.3f, mult %.3f -> %.3f (%.1fx adjustment)%n",
                        param.parameter, param.identification != null ? param.identification : "",
                        avgCoverage, currentMult, newMult, newMult / currentMult);
            }
            
            return false; // Continue searching

        } else if (foundBetter) {
            // Found better builds - record them and reduce multipliers to focus more on maximizing value
            bI.bestBuilds = new BuildList(buildList);
            BuildProgressInfo.addAAttempt(bI.getId(), "Found better builds! Best value: " + bI.bestBuilds.getBuilds().getFirst().value);
            
            final double DECAY_FACTOR = 0.8; // Reduce emphasis on minimums to focus more on maximizing value
            final double MIN_MULT = 0.05;
            
            bI.minPercents.replaceAll((param, currentMult) -> {
                double newMult = currentMult * DECAY_FACTOR;
                return Math.max(MIN_MULT, newMult);
            });

            return false; // Continue searching with adjusted multipliers
        }

        // No improvement - stop searching
        BuildProgressInfo.addAAttempt(bI.getId(), "No improvement found. Stopping search.");
        return true;
    }

    // Helper to run expand + prune async and return a future
    private CompletableFuture<BuildList> expandAndPruneAsync(BuildList builds, Set<WynnItem> items,
                                                             BiConsumer<Build, WynnItem> setter,
                                                             BuildInfo bI) {
        return AsyncUtils.runAsync(() -> {
            builds.expand(items, setter);
            builds.prune(bI);
            return builds;
        });
    }

    public CompletableFuture<BuildList> expendAndPruneAllAsync(BuildInfo bI,
                                                               List<Pair<Set<WynnItem>, BiConsumer<Build, WynnItem>>> allItemSetters,
                                                               List<Function<Build, WynnItem>> getters) {

        // setter 0 is weapon
        Pair<Set<WynnItem>, BiConsumer<Build, WynnItem>> weaponSetter = allItemSetters.getFirst();

        // order is: boots -> leggings -> chesplate -> helmet -> necklace -> bracelet -> ring -> ring
        List<CompletableFuture<BuildList>> stage0Futures = new ArrayList<>(); // contains 8 buildLists weapon + each item

        // Expand weapon ONCE
        WynnItem providedWeapon = getters.getFirst().apply(bI.getBuild());
        CompletableFuture<BuildList> withWeapon;
        if (providedWeapon != null) {
            List<Build> builds = new ArrayList<>();
            Build build = new Build();
            build.setWeapon(providedWeapon);
            builds.add(build);
            withWeapon = CompletableFuture.completedFuture(new BuildList(builds));
        } else {
            withWeapon = expandAndPruneAsync(new BuildList(List.of(new Build())), weaponSetter.first(), weaponSetter.second(), bI);
        }


        // Then branch off into 8 futures
        bI.progress("generating item pairs", 1);
        for (int i = 1; i < 9; i++) {
            Pair<Set<WynnItem>, BiConsumer<Build, WynnItem>> otherSetter = allItemSetters.get(i);
            Function<Build, WynnItem> getter = getters.get(i);

            CompletableFuture<BuildList> future =
                    withWeapon.thenCompose(weaponBuilds -> {
                        WynnItem providedItem = getter.apply(bI.getBuild());
                        List<Build> copiedBuilds = weaponBuilds.getBuilds().stream()
                                .map(Build::new) // make a fresh copy of each build
                                .toList();

                        BuildList branch = new BuildList(new ArrayList<>(copiedBuilds));
                        if (providedItem != null) {
                            branch.getBuilds().forEach(build -> otherSetter.second().accept(build, providedItem));
                            return CompletableFuture.completedFuture(branch);
                        } else {
                            return expandAndPruneAsync(branch, otherSetter.first(), otherSetter.second(), bI);
                        }
                    });

            stage0Futures.add(future);
        }

        // boots + leggings
        CompletableFuture<BuildList> pair1 = stage0Futures.get(0)
                .thenCombine(stage0Futures.get(1), (listA, listB) -> {
                    bI.progress("Starting pairing", 4);
                    BuildList merged = merge(listA, listB);
                    merged.prune(bI);
                    bI.progress("finished pairing", 4);
                    logBuildList("pair1", listA, listB, merged);
                    return merged;
                });

        // chestplate + helmet
        CompletableFuture<BuildList> pair2 = stage0Futures.get(2)
                .thenCombine(stage0Futures.get(3), (listA, listB) -> {
                    bI.progress("Starting pairing", 4);
                    BuildList merged = merge(listA, listB);
                    merged.prune(bI);
                    bI.progress("finished pairing", 4);
                    logBuildList("pair2", listA, listB, merged);
                    return merged;
                });

        // necklace + bracelet
        CompletableFuture<BuildList> pair3 = stage0Futures.get(4)
                .thenCombine(stage0Futures.get(5), (listA, listB) -> {
                    bI.progress("Starting pairing", 4);
                    BuildList merged = merge(listA, listB);
                    merged.prune(bI);
                    bI.progress("finished pairing", 4);
                    logBuildList("pair3", listA, listB, merged);
                    return merged;
                });

        // ring + ring
        CompletableFuture<BuildList> pair4 = stage0Futures.get(6)
                .thenCombine(stage0Futures.get(7), (listA, listB) -> {
                    bI.progress("Starting pairing", 4);
                    BuildList merged = merge(listA, listB);
                    merged.prune(bI);
                    bI.progress("finished pairing", 4);
                    logBuildList("pair4", listA, listB, merged);
                    return merged;
                });


        // all 4 armour pieces
        CompletableFuture<BuildList> quad1 = pair1
                .thenCombine(pair2, (listA, listB) -> {
                    bI.progress("Starting quad", 2);
                    BuildList merged = merge(listA, listB);
                    merged.prune(bI);
                    bI.progress("finished quad", 2);
                    logBuildList("quad1", listA, listB, merged);
                    return merged;
                });

        // all 4 accessories
        CompletableFuture<BuildList> quad2 = pair3
                .thenCombine(pair4, (listA, listB) -> {
                    bI.progress("Starting quad", 2);
                    BuildList merged = merge(listA, listB);
                    merged.prune(bI);
                    bI.progress("finished quad", 2);
                    logBuildList("quad2", listA, listB, merged);
                    return merged;
                });

        return quad1.thenCombine(quad2, (listA, listB) -> {
            bI.progress("starting final build check " + listA.getBuilds().size() * listB.getBuilds().size() + " builds", 1);
            BuildList merged = merge(listA, listB);
            logBuildList("final", listA, listB, merged);
            boolean done = merged.finalPrune(bI);
            if (done) {
                bI.progress("done", 1);
                return CompletableFuture.completedFuture(bI.bestBuilds);
            }
            else {
                bI.progress("retrying", 1);
                return expendAndPruneAllAsync(bI, allItemSetters, getters);
            }

        }).thenCompose(f -> f).exceptionally(ex -> {
            ex.printStackTrace();
            return new BuildList(Collections.emptyList());
        });
    }


    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < buildList.size(); i++) {
            sb.append(i + 1)
                    .append(".\n")
                    .append(buildList.get(i))
                    .append("\n");
        }
        return sb.toString();
    }

    // Helper to log BuildList contents and non-null slots
    private static void logBuildList(String prefix, BuildList listA, BuildList listB, BuildList merged) {

        boolean logging = false;
        if (!logging) return;

        Set<Set<String>> listANotNull = getNotNullSlots(listA);
        Set<Set<String>> listBNotNull = getNotNullSlots(listB);
        Set<Set<String>> mergedNotNull = getNotNullSlots(merged);

        StringBuilder sb = new StringBuilder();

        sb.append("\n").append(prefix);
        sb.append("\nListA\n");
        if (listANotNull.size() == 1) {
            sb.append("Non-null slots: ").append(listANotNull.iterator().next());
            sb.append("\n");
        } else {
            sb.append("Warning: Builds have different non-null slots!\n");
            int index = 1;
            for (Set<String> slots : listANotNull) {
                sb.append(" Option ").append(index++).append(": ").append(slots).append("\n");
            }
        }
        sb.append("ListB\n");
        if (listBNotNull.size() == 1) {
            sb.append("Non-null slots: ").append(listBNotNull.iterator().next());
            sb.append("\n");
        } else {
            sb.append("Warning: Builds have different non-null slots!\n");
            int index = 1;
            for (Set<String> slots : listBNotNull) {
                sb.append(" Option ").append(index++).append(": ").append(slots).append("\n");
            }
        }
        sb.append("Merged into\n");
        if (mergedNotNull.size() == 1) {
            sb.append("Non-null slots: ").append(mergedNotNull.iterator().next());
            sb.append("\n");
        } else {
            sb.append("Warning: Builds have different non-null slots!\n");
            int index = 1;
            for (Set<String> slots : mergedNotNull) {
                sb.append(" Option ").append(index++).append(": ").append(slots).append("\n");
            }
        }

        System.out.println(sb);
    }

    private static Set<Set<String>> getNotNullSlots(BuildList list) {
        Set<Set<String>> uniqueSlotSets = new HashSet<>();
        for (Build b : list.getBuilds()) {
            uniqueSlotSets.add(getNotNullSlots(b));
        }
        return uniqueSlotSets;
    }

    private static Set<String> getNotNullSlots(Build b) {
        Set<String> nonNullSlots = new HashSet<>();
        if (b.getWeapon() != null) nonNullSlots.add("weapon");
        if (b.getHelmet() != null) nonNullSlots.add("helmet");
        if (b.getChestplate() != null) nonNullSlots.add("chestplate");
        if (b.getLeggings() != null) nonNullSlots.add("leggings");
        if (b.getBoots() != null) nonNullSlots.add("boots");
        if (b.getRing1() != null) nonNullSlots.add("ring1");
        if (b.getRing2() != null) nonNullSlots.add("ring2");
        if (b.getBracelet() != null) nonNullSlots.add("bracelet");
        if (b.getNecklace() != null) nonNullSlots.add("necklace");
        return nonNullSlots;
    }
}


