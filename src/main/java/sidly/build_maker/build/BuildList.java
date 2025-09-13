package sidly.build_maker.build;

import sidly.build_maker.AsyncUtils;
import sidly.build_maker.WynnItem;

import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.function.BiConsumer;
import java.util.function.Function;

public class BuildList {
    private List<Build> buildList;

    //TODO
    private int progress = 0;
    private int maxProgress = 0;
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

    private String getProgress() {
        if (maxProgress == 0) return "0%";
        double percent = ((double) progress / maxProgress) * 100;
        return String.format("%.1f%%", percent);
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
        buildList = buildList.stream()
                .peek(build -> build.calculateManualSkillPoints(bI))
                .sorted(Comparator.comparingDouble(bI::getValue).reversed())
                .limit(bI.getPerItem())
                .toList();
    }

    public void finalPrune(BuildInfo bI) {
        buildList = buildList.stream()
                .peek(build -> build.calculateManualSkillPoints(bI))
                .filter(build -> build.meetsRequirements(bI.isGuildTome()))
                .sorted(Comparator.comparingDouble(bI::getValue).reversed())
                .limit(bI.getOutputQuantity())
                .toList().reversed();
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

        CompletableFuture<BuildList> pair1 = stage0Futures.get(0)
                .thenCombine(stage0Futures.get(1), (listA, listB) -> {
                    BuildList merged = merge(listA, listB);
                    merged.prune(bI);

                    logBuildList("pair1", listA, listB, merged);
                    return merged;
                });

        CompletableFuture<BuildList> pair2 = stage0Futures.get(2)
                .thenCombine(stage0Futures.get(3), (listA, listB) -> {
                    BuildList merged = merge(listA, listB);
                    merged.prune(bI);

                    logBuildList("pair2", listA, listB, merged);
                    return merged;
                });

        CompletableFuture<BuildList> pair3 = stage0Futures.get(4)
                .thenCombine(stage0Futures.get(5), (listA, listB) -> {
                    BuildList merged = merge(listA, listB);
                    merged.prune(bI);

                    logBuildList("pair3", listA, listB, merged);
                    return merged;
                });

        CompletableFuture<BuildList> pair4 = stage0Futures.get(6)
                .thenCombine(stage0Futures.get(7), (listA, listB) -> {
                    BuildList merged = merge(listA, listB);
                    merged.prune(bI);

                    logBuildList("pair4", listA, listB, merged);
                    return merged;
                });


        CompletableFuture<BuildList> quad1 = pair1
                .thenCombine(pair2, (listA, listB) -> {
                    BuildList merged = merge(listA, listB);
                    merged.prune(bI);

                    logBuildList("quad1", listA, listB, merged);
                    return merged;
                });

        CompletableFuture<BuildList> quad2 = pair3
                .thenCombine(pair4, (listA, listB) -> {
                    BuildList merged = merge(listA, listB);
                    merged.prune(bI);

                    logBuildList("quad2", listA, listB, merged);
                    return merged;
                });

        return quad1.thenCombine(quad2, (listA, listB) -> {
            BuildList merged = merge(listA, listB);

            logBuildList("final", listA, listB, merged);
            merged.finalPrune(bI);
            return merged;
        }).exceptionally(ex -> {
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


