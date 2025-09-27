package sidly.build_maker.build;


import sidly.build_maker.Main;
import sidly.build_maker.UI.BuildProgressInfo;
import sidly.build_maker.UI.Parameter;
import sidly.build_maker.UI.ParameterSubOption;
import sidly.build_maker.enums.Identification;

import java.util.*;
import java.util.function.Consumer;

public class BuildInfo {
    public static final int MAX_RETRIES = 10; // Prevent infinite loops with intelligent adjustments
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
    private final int level;
    private final boolean allowMythics;
    private final int minDura;

    public Map<BuildParameter, Double> minPercents = new HashMap<>(); // stored as multipliers
    public BuildList bestBuilds = null;
    public int retryCount = 0;
    public int attemptCount = 1;

    public void setProgressCallback(Consumer<String> progressCallback) {
        this.progressCallback = progressCallback;
    }

    public int getId() { return id; }

    public int getMinDura() {
        return minDura;
    }

    public double getValue(Build build) {
        double maxValue = paramList.getMax().getValue(build, this);
        build.value = maxValue;
        
        // Count items in build (out of 9 total possible)
        int itemsInBuild = (int) build.getAllItems().stream().filter(java.util.Objects::nonNull).count();
        
        List<BuildParameter> mins = new ArrayList<>(paramList.getMins());
        SkillPoints reqs = getBuild().getSkillPointReqs();
        if (reqs.strength > 0) mins.add(new BuildParameter(Parameter.IDENTIFICATION, Identification.RAW_STRENGTH, ParameterSubOption.MINIMUM_VALUE, reqs.strength));
        if (reqs.dexterity > 0) mins.add(new BuildParameter(Parameter.IDENTIFICATION, Identification.RAW_DEXTERITY, ParameterSubOption.MINIMUM_VALUE, reqs.dexterity));
        if (reqs.intelligence > 0) mins.add(new BuildParameter(Parameter.IDENTIFICATION, Identification.RAW_INTELLIGENCE, ParameterSubOption.MINIMUM_VALUE, reqs.intelligence));
        if (reqs.defence > 0) mins.add(new BuildParameter(Parameter.IDENTIFICATION, Identification.RAW_DEFENCE, ParameterSubOption.MINIMUM_VALUE, reqs.defence));
        if (reqs.agility > 0) mins.add(new BuildParameter(Parameter.IDENTIFICATION, Identification.RAW_AGILITY, ParameterSubOption.MINIMUM_VALUE, reqs.agility));

        
        // Handle complete builds (9 items) vs partial builds differently
        if (itemsInBuild == 9) {
            // Complete build - check if requirements can be met
            boolean meetsAllMins = true;
            double totalDeficit = 0.0;
            
            for (BuildParameter minParam : mins) {
                double required = minParam.value;
                double actual = minParam.getValue(build, this);
                if (required > 0 && actual < required) {
                    meetsAllMins = false;
                    totalDeficit += (required - actual) / required; // Normalized deficit
                }
            }
            
            if (meetsAllMins) {
                // Perfect! Meets all requirements, just return max value
                build.value = maxValue;
                return build.value;
            } else {
                // Doesn't meet requirements - apply penalty but prioritize max value
                // Use a moderate penalty that doesn't completely override max value differences
                double avgMultiplier = minPercents.values().stream().mapToDouble(Double::doubleValue).average().orElse(1.0);
                double penalty = totalDeficit * avgMultiplier * 10; // Much smaller penalty than before
                build.value = maxValue - penalty;
                return build.value;
            }
        } else {
            // Partial build - evaluate based on realistic combinatorial potential
            // Don't just scale requirements - consider if the combination could realistically meet them
            
            double minScore = 0.0;
            for (BuildParameter minParam : mins) {
                minPercents.putIfAbsent(minParam, 1.0);
                double multiplier = minPercents.get(minParam);
                
                double required = minParam.value;
                double actual = minParam.getValue(build, this);
                
                // For partial builds, be much more optimistic about meeting requirements
                // The key insight: if we have some positive contribution, assume we can find 
                // complementary items to reach the target
                double ratio;
                if (required <= 0) {
                    ratio = 1.0; // No requirement
                } else if (actual >= required) {
                    ratio = 1.0; // Already meeting requirement
                } else if (actual > 0) {
                    // Partial positive contribution - be optimistic about completing it
                    // Scale based on how much of the requirement we're meeting so far
                    double completionRatio = actual / required;
                    double remainingSlots = 9 - itemsInBuild;
                    double optimism = Math.min(2.0, 1.0 + remainingSlots * 0.2); // More optimistic with more slots remaining
                    ratio = completionRatio * optimism;
                    ratio = Math.min(ratio, 1.2); // Cap optimism
                } else if (actual >= -required * 0.5) {
                    // Small negative contribution - can probably be offset
                    double remainingSlots = 9 - itemsInBuild;
                    if (remainingSlots >= 3) {
                        ratio = 0.5; // Neutral - assume we can compensate
                    } else {
                        ratio = actual / required; // Less optimistic with fewer slots
                    }
                } else {
                    // Large negative contribution - penalize but not too harshly
                    ratio = actual / required;
                    ratio = Math.max(ratio, -1.0); // Cap penalty
                }
                
                minScore += multiplier * ratio;
            }
            
            // Scale the max value based on completion but be more conservative
            // Don't assume perfect linear scaling
            double scalingFactor = itemsInBuild > 0 ? 
                Math.min(9.0 / itemsInBuild, 2.0) : 1.0; // Cap scaling to avoid wild overestimates
            double scaledMaxValue = maxValue * scalingFactor;
            
            build.value = scaledMaxValue + minScore;
            return build.value;
        }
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
        progressCounts.merge(string, 1, Integer::sum);
        int count = progressCounts.getOrDefault(string, 0);

        // total attempts = max
        int attemptProgress = (count % max) + 1;

        String progress;
        if (max == 1) {
            progress = string + " attempt " + attemptCount;
        } else progress = string + " " + attemptProgress + "/" + max + " attempt " + attemptCount;

        BuildProgressInfo.setProgress(getId(), progress);
        progressCallback.accept(""); // this doesnt use the string rn its just an updater
    }

    public int getLevel() {
        return this.level;
    }

    public boolean isAllowMythics() {
        return allowMythics;
    }

    public int getMaxSp() {
        int spFromLevel = Math.min(this.level - 1, 100) * 2;
        if (this.level >= 105 && this.guildTome) return spFromLevel + 4;
        else return spFromLevel;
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
        this.level = builder.level;
        this.allowMythics = builder.allowMythics;
        this.minDura = builder.minDura;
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
        private int level;
        private boolean allowMythics;
        private int minDura;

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

        public Builder level(int level) {
            this.level = level;
            return this;
        }

        public Builder allowMythics(boolean mythics) {
            this.allowMythics = mythics;
            return this;
        }

        public Builder minDura(int durability) {
            this.minDura = durability;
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
