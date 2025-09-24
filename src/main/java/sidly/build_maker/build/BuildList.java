package sidly.build_maker.build;

import sidly.build_maker.AsyncUtils;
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
                                    double actual   = minParam.getValue(build, bI);
                                    if (required <= 0) return 0.0;
                                    return actual / required;
                                })
                                .average() //TODO average should ignore outliers or something maybe
                                .orElse(0.0)
                ));

        buildList = buildList.stream()
                .peek(build -> build.calculateManualSkillPoints(bI))
                .filter(build -> build.meetsRequirements(bI))
                .sorted(Comparator.comparingDouble(build -> bI.getParamList().getMax().getValue((Build) build, bI)).reversed()) //TODO use build.value
                .collect(Collectors.collectingAndThen(
                        Collectors.toCollection(LinkedHashSet::new),
                        list -> list.stream()
                                .limit(bI.getOutputQuantity())
                                .toList()
                ))
                .reversed();

        return adjustMinPercents(bI, getBuilds(), avgCoverageByParam);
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

        if (noBestYet) {
            // === Parameters you can tweak ===
            final double TARGET = 1.0;
            final double MIN_COVERAGE = 0.05; // clamp coverage to avoid 0 or large division
            final double DAMPING = 0.4;       // 0..1, 1 = full update instantly, lower = slower
            final double MIN_MULT = 0.01;      // lower bound on multipliers
            final double MAX_MULT = 500.0;     // upper bound on multipliers

            // === Build raw adjustment factors for each parameter ===
            Map<BuildParameter, Double> factors = new HashMap<>();
            for (Map.Entry<BuildParameter, Double> e : avgCoverageByParam.entrySet()) {
                double avg = e.getValue();
                double safeAvg = Math.max(avg, MIN_COVERAGE);
                double f = TARGET / safeAvg; // >1 if avg < target
                factors.put(e.getKey(), f);
                System.out.printf("Average coverage for %s%s: %.3f -> factor %.3f%n",
                        e.getKey().parameter, e.getKey().identification, avg, f);
            }

            // === Compute geometric mean to normalize scale ===
            double logSum = factors.values().stream().mapToDouble(Math::log).sum();
            double geoMean = Math.exp(logSum / Math.max(1, factors.size()));

            // === Apply damped, normalized, clamped updates ===
            bI.minPercents.replaceAll((param, oldMult) -> {
                double f = factors.getOrDefault(param, 1.0);
                double normalizedFactor = f / geoMean;
                double newMult = oldMult * Math.pow(normalizedFactor, DAMPING);
                newMult = Math.max(MIN_MULT, Math.min(MAX_MULT, newMult));
                return newMult;
            });

            System.out.println("Updated multipliers (normalized/damped): " + bI.minPercents);
            return false;

        } else if (foundBetter) {
            // === Record the new best and gently decay multipliers ===
            bI.bestBuilds = new BuildList(buildList);
            System.out.println("New best value: " + bI.bestBuilds.getBuilds().getFirst().value);

            bI.minPercents.replaceAll((param, value) -> {
                double decayed = value * 0.9;
                return Math.max(0.1, decayed); // optional clamp
            });

            System.out.println("Updated multipliers (decay): " + bI.minPercents);
            return false;
        }

        return true; // nothing changed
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


