package sidly.build_maker.build;


import sidly.build_maker.UI.Parameter;
import sidly.build_maker.UI.ParameterSubOption;
import sidly.build_maker.enums.Identification;

import java.util.*;
import java.util.function.Consumer;

public class BuildInfo {
    private static int idCounter = 0;

    private final BuildParameterList paramList;
    private final int perItem;
    private final int outputQuantity;
    private final boolean guildTome;
    private final Build build;
    private Consumer<String> progressCallback;
    private final int id;
    private final List<Pair<Identification, Double>> consumables;
    private final DamageTypes abilityDamageTypes;
    private final long startTime;
    private long endTime = 0;
    private final Map<String, Integer> progressCounts = new HashMap<>();

    public Map<BuildParameter, Double> minPercents = new HashMap<>(); // stored as multipliers
    public BuildList bestBuilds = null;

    public void setProgressCallback(Consumer<String> progressCallback) {
        this.progressCallback = progressCallback;
    }

    public int getId() { return id; }

    public double getValue(Build build) {
        double maxValue = paramList.getMax().getValue(build, this);
        build.value = maxValue;

        List<BuildParameter> mins = new ArrayList<>(paramList.getMins());
        SkillPoints reqs = getBuild().getSkillPointReqs();
        if (reqs.strength > 0) mins.add(new BuildParameter(Parameter.IDENTIFICATION, Identification.RAW_STRENGTH, ParameterSubOption.MINIMUM_VALUE, reqs.strength));
        if (reqs.dexterity > 0) mins.add(new BuildParameter(Parameter.IDENTIFICATION, Identification.RAW_DEXTERITY, ParameterSubOption.MINIMUM_VALUE, reqs.dexterity));
        if (reqs.intelligence > 0) mins.add(new BuildParameter(Parameter.IDENTIFICATION, Identification.RAW_INTELLIGENCE, ParameterSubOption.MINIMUM_VALUE, reqs.intelligence));
        if (reqs.defence > 0) mins.add(new BuildParameter(Parameter.IDENTIFICATION, Identification.RAW_DEFENCE, ParameterSubOption.MINIMUM_VALUE, reqs.defence));
        if (reqs.agility > 0) mins.add(new BuildParameter(Parameter.IDENTIFICATION, Identification.RAW_AGILITY, ParameterSubOption.MINIMUM_VALUE, reqs.agility));

        double score = 0.0;
        for (BuildParameter minParam : mins) {
            minPercents.putIfAbsent(minParam, 1.0);
            double multiplier = minPercents.get(minParam);

            double required = minParam.value;
            double actual   = minParam.getValue(build, this);

            // normalized ratio: actual / required (treat negatives as 0)
            double ratio;
            if (required == 0) ratio = 1.0;
            else ratio = actual / required;

            ratio = Math.max(ratio, -2.0);
            ratio = Math.min(ratio, 2.0);

            score += multiplier * ratio;
        }

        return maxValue + score;
    }

    // remember to calculate skill points before calling this
    public double getValueDep(Build build) {
        double maxValue =  paramList.getMax().getValue(build, this);
        build.value = maxValue;
        List<BuildParameter> mins = new ArrayList<>(paramList.getMins());
        SkillPoints reqs = getBuild().getSkillPointReqs();
        if (reqs.strength > 0) mins.add(new BuildParameter(Parameter.IDENTIFICATION, Identification.RAW_STRENGTH, ParameterSubOption.MINIMUM_VALUE, reqs.strength));
        if (reqs.dexterity > 0) mins.add(new BuildParameter(Parameter.IDENTIFICATION, Identification.RAW_DEXTERITY, ParameterSubOption.MINIMUM_VALUE, reqs.dexterity));
        if (reqs.intelligence > 0) mins.add(new BuildParameter(Parameter.IDENTIFICATION, Identification.RAW_INTELLIGENCE, ParameterSubOption.MINIMUM_VALUE, reqs.intelligence));
        if (reqs.defence > 0) mins.add(new BuildParameter(Parameter.IDENTIFICATION, Identification.RAW_DEFENCE, ParameterSubOption.MINIMUM_VALUE, reqs.defence));
        if (reqs.agility > 0) mins.add(new BuildParameter(Parameter.IDENTIFICATION, Identification.RAW_AGILITY, ParameterSubOption.MINIMUM_VALUE, reqs.agility));

        double score = 0;
        for (BuildParameter minParam : mins) {
            minPercents.putIfAbsent(minParam, 1.0);
            double multiplier = minPercents.get(minParam);
            double value = multiplier > 0 ? minParam.getValue(build, this) * multiplier : 0.0;
            score += value;
        }
        return score + maxValue;


        /*
        boolean debug = false;

        // === Current build state ===
        double rawValue   = paramList.getMax().getValue(build, this);
        int itemsInBuild  = (int) build.getAllItems().stream().filter(Objects::nonNull).count();
        // TODO use items in build to force meeting all different reqs based on if the build is almost conplete or not

        double target = paramList.getMax().value;
        double scaledValue = rawValue / 9.0 * itemsInBuild;
        double normalizedValue = scaledValue / target;

        if (debug) System.out.println("raw value: " + rawValue);

        // contribution for specified min-reqs
        int m = paramList.getMins().size();
        List<Double> contribList = new ArrayList<>();
        for (int i = 0; i < m; i++) {
            BuildParameter param = paramList.getMins().get(i);
            double val = param.getValue(build, this);
            double req   = param.value;

            if (req > 0) {
                double ratio = val / req;
                contribList.add(Math.min(ratio, 1.0));
            }
        }

        // item reqs TODO negative skill points count toward bad
        SkillPoints bonus = build.getBonusSkillPoints(true);
        SkillPoints reqs = getBuild().getSkillPointReqs();
        if(debug) System.out.println("requires" + reqs);
        if(debug) System.out.println("gives" + bonus);
        if (reqs.strength > 0)     contribList.add((double) bonus.strength / reqs.strength);
        if (reqs.dexterity > 0)    contribList.add((double) bonus.dexterity / reqs.dexterity);
        if (reqs.intelligence > 0) contribList.add((double) bonus.intelligence / reqs.intelligence);
        if (reqs.defence > 0)      contribList.add((double) bonus.defence / reqs.defence);
        if (reqs.agility > 0)      contribList.add((double) bonus.agility / reqs.agility);


        if(debug) System.out.println(contribList);

        double minContrib = contribList.stream().min(Double::compare).orElse(0.0);
        double coverageRatio = 9.0 / itemsInBuild;
        double contribSum = contribList.stream().mapToDouble(Double::doubleValue).sum();
        double balanceScore = contribSum * minContrib * coverageRatio;
        balanceScore = (minContrib < 0 && contribSum < 0) ? -Math.abs(balanceScore) : balanceScore; // ensure negative result if both parts are negative

        double score = normalizedValue + balanceScore * normalizedValue;
        score = (normalizedValue < 0 && balanceScore < 0) ? -Math.abs(score) : score; // ensure negative result if both parts are negative


        // === Weighting: scale based on target ===
        // - Lower target -> shift weight toward balanceScore
        // - Higher target -> shift weight toward scaledValue
        double score = normalizedValue + balanceScore;

        if (debug) {
            System.out.println("minContrib: " + minContrib);
            System.out.println("coverageRatio: " + coverageRatio);
            System.out.println("balanceScore: " + balanceScore);
            System.out.println("scaledValue: " + scaledValue);
            System.out.println("normalizedValue: " + normalizedValue);
            //System.out.println("valueRatio: " + valueRatio);
            System.out.println("final score: " + score);
        }

        return score;

         */
    }

    public void progress(String string, int max) {
        if (max == 1) {
            progressCallback.accept(string);
            return;
        }

        progressCounts.merge(string, 1, Integer::sum);
        int count = progressCounts.getOrDefault(string, 0);

        // total attempts = max
        int attemptNumber = (count / max) + 1;
        int attemptProgress = (count % max) + 1;

        progressCallback.accept(string + " " + attemptProgress + "/" + max + " attempt " + attemptNumber);

    }

    public BuildParameterList getParamList() {
        return paramList;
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

    public DamageTypes getAbilityDamageTypes() {
        return abilityDamageTypes;
    }

    public long getTimePassed() {
        return (endTime == 0) ? System.currentTimeMillis() - startTime : endTime - startTime;
    }

    public void end() {
        this.endTime = System.currentTimeMillis();
    }

    public List<Pair<Identification, Double>> getConsumables() {
        return consumables;
    }

    public BuildInfo(Builder builder) {
        this.paramList = builder.paramList;
        this.perItem = builder.perItem;
        this.outputQuantity = builder.outputQuantity;
        this.guildTome = builder.guildTome;
        this.build = builder.build;
        this.id = idCounter++;
        this.consumables = builder.consumables;
        this.abilityDamageTypes = builder.abilityDamageTypes;
        this.startTime = builder.startTime;
    }
    public static class Builder {
        private BuildParameterList paramList;
        private int perItem;
        private int outputQuantity;
        private boolean guildTome;
        private Build build;
        private List<Pair<Identification, Double>> consumables;
        private DamageTypes abilityDamageTypes;
        private long startTime;

        public Builder paramList(BuildParameterList paramList) {
            this.paramList = paramList;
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

        public Builder abilityDamageTypes(DamageTypes dmgTypes) {
            this.abilityDamageTypes = dmgTypes;
            return this;
        }

        public BuildInfo build() {
            this.startTime = System.currentTimeMillis();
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
                .map(pair -> pair.first() + "=" + pair.second())
                .toList()
                .toString();
    }
}
