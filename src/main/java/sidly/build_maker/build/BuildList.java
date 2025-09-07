package sidly.build_maker.build;

import sidly.build_maker.WynnItem;

import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.stream.Stream;

public class BuildList {
    private List<Build> buildList;
    private int progress = 0;
    private int maxProgress = 0;
    private final long startTime;
    private long endTime = 0;

    private String getProgress() {
        if (maxProgress == 0) return "0%";
        double percent = ((double) progress / maxProgress) * 100;
        return String.format("%.1f%%", percent);
    }

    public List<Build> getBuilds() {
        return this.buildList;
    }

    public long getTimePassed() {
        return (endTime == 0) ? System.currentTimeMillis() - startTime : endTime - startTime;
    }

    public BuildList(List<Build> builds) {
        this.buildList = builds;
        this.startTime = System.currentTimeMillis();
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

    public void prune(ValueFunction valueFunc, int perItem, boolean guildTome) {
        buildList = buildList.stream()
                .peek(build -> build.calculateManualSkillPoints(guildTome))
                .sorted(Comparator.comparingDouble(valueFunc::getValue).reversed())
                .limit(perItem)
                .toList();
    }

    public void finalPrune(ValueFunction valueFunc, int outPutQuantity, boolean guildTome) {
        buildList = buildList.stream()
                .peek(build -> build.calculateManualSkillPoints(guildTome))
                .filter(build -> build.meetsRequirements(guildTome))
                .sorted(Comparator.comparingDouble(valueFunc::getValue).reversed())
                .limit(outPutQuantity)
                .toList();

        endTime = System.currentTimeMillis();
    }

    public void expendAndPruneAll(BuildInfo bI, List<Pair<Set<WynnItem>, BiConsumer<Build, WynnItem>>> allItemSetters, List<Function<Build, WynnItem>> getters) {
        maxProgress = allItemSetters.size() - 1;
        for (int i = 0; i < allItemSetters.size(); i++) {
            if (Thread.currentThread().isInterrupted()) {
                System.out.println("Build generation cancelled!");
                return;
            }
            progress = i;
            bI.getProgressCallback().accept(getProgress());
            if (getters.get(i).apply(bI.getBuild()) != null) continue;

            Pair<Set<WynnItem>, BiConsumer<Build, WynnItem>> setter = allItemSetters.get(i);
            expand(setter.getFirst(), setter.getSecond());
            if (i == allItemSetters.size() - 1) {
                finalPrune(bI.getValueFunc(), bI.getOutputQuantity(), bI.isGuildTome());
            }else prune(bI.getValueFunc(), bI.getPerItem(), bI.isGuildTome());
        }
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        int size = buildList.size();
        for (int i = size - 1; i >= 0; i--) {
            sb.append(i + 1)
                    .append(".\n")
                    .append(buildList.get(i))
                    .append("\n");
        }
        return sb.toString();
    }
}
