package sidly.build_maker.build;


import sidly.build_maker.enums.Identification;

import java.util.List;
import java.util.function.Consumer;

public class BuildInfo {
    private static int idCounter = 0;

    private final ValueFunction valueFunc;
    private final int perItem;
    private final int outputQuantity;
    private final boolean guildTome;
    private final Build build;
    private Consumer<String> progressCallback;
    private final int id;
    private List<Pair<Identification, Double>> consumables;

    public void setProgressCallback(Consumer<String> progressCallback) {
        this.progressCallback = progressCallback;
    }

    public int getId() { return id; }

    public Consumer<String> getProgressCallback() {
        return progressCallback;
    }

    public ValueFunction getValueFunc() {
        return valueFunc;
    }

    public int getPerItem() {
        return perItem;
    }

    public int getOutputQuantity() {
        return outputQuantity;
    }

    public boolean isGuildTome() {
        return guildTome;
    }

    public Build getBuild() {
        return this.build;
    }

    public List<Pair<Identification, Double>> getConsumables() {
        return consumables;
    }

    public BuildInfo(Builder builder) {
        this.valueFunc = builder.valueFunc;
        this.perItem = builder.perItem;
        this.outputQuantity = builder.outputQuantity;
        this.guildTome = builder.guildTome;
        this.build = builder.build;
        this.id = idCounter++;
        this.consumables = builder.consumables;
    }
    public static class Builder {
        private ValueFunction valueFunc;
        private int perItem;
        private int outputQuantity;
        private boolean guildTome;
        private Build build;
        private List<Pair<Identification, Double>> consumables;

        public Builder valueFunc(ValueFunction valueFunc) {
            this.valueFunc = valueFunc;
            return this;
        }

        public Builder perItem(int perItem) {
            this.perItem = perItem;
            return this;
        }

        public Builder outputQuantity(int outputQuantity) {
            this.outputQuantity = outputQuantity;
            return this;
        }

        public Builder guildTome(boolean guildTome) {
            this.guildTome = guildTome;
            return this;
        }

        public Builder addBuild(Build build) {
            this.build = build;
            return this;
        }

        public Builder consumables(List<Pair<Identification, Double>> consumables) {
            this.consumables = consumables;
            return this;
        }

        public BuildInfo build() {
            return new BuildInfo(this);
        }
    }


    @Override
    public String toString() {
        return "BuildInfo{" +
                "perItem=" + perItem +
                ", outputQuantity=" + outputQuantity +
                ", guildTome=" + guildTome +
                ", build[" + build.toStringInline() + "]" +
                ", consumables=" + formatConsumables() +
                "}";
    }

    private String formatConsumables() {
        if (consumables == null || consumables.isEmpty()) {
            return "[]";
        }
        return consumables.stream()
                .map(pair -> pair.getFirst() + "=" + pair.getSecond())
                .toList()
                .toString();
    }
}
