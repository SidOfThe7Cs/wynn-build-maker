package sidly.build_maker.build;

import sidly.build_maker.UI.Parameter;
import sidly.build_maker.UI.ParameterSubOption;

import java.util.ArrayList;
import java.util.List;

public record BuildParameterList(List<BuildParameter> buildParameters) {

    public boolean contains(Parameter param) {
        return buildParameters.stream()
                .anyMatch(buildParameter -> buildParameter.parameter == param);
    }

    public String getTooltipInfo() {
        // Collect MAXIMIZE_PERCENT parameters
        List<BuildParameter> maxParams = buildParameters.stream()
                .filter(p -> p.subOption == ParameterSubOption.MAXIMIZE_PERCENT)
                .toList();

        if (maxParams.isEmpty()) return "";

        // Get raw values
        List<Double> values = maxParams.stream()
                .map(p -> p.value)
                .toList();

        // Find the smallest value to normalize everything so min = 1
        double minValue = values.stream().mapToDouble(d -> d).min().orElse(1.0);

        // Build the single-line tooltip
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < maxParams.size(); i++) {
            BuildParameter param = maxParams.get(i);
            double scaledValue = values.get(i) / minValue;
            sb.append(String.format("%.2f", scaledValue))
                    .append(" ")
                    .append(param.parameter.name());
            if (i < maxParams.size() - 1) sb.append(" = ");
        }

        return sb.toString();
    }


    public boolean normalizeMaximums() {
        double totalPercent = 0;

        for (BuildParameter param : buildParameters) {
            if (param.subOption == ParameterSubOption.MAXIMIZE_PERCENT) {
                totalPercent += param.value;
            }
        }

        if (totalPercent == 0) return false; // fail if no maximums

        double multiplier = (100 / totalPercent);

        buildParameters.stream().forEach(buildParameter -> buildParameter.multiplyPercent(multiplier));

        return true;
    }

    public ValueFunction getValueFunction() {
        List<Pair<BuildParameter, Double>> weightedParams = new ArrayList<>();

        for (BuildParameter param : buildParameters) {
            if (param.subOption != ParameterSubOption.MAXIMIZE_PERCENT) continue;

            // Convert percentage to fraction
            double weight = param.value / 100.0;

            weightedParams.add(new Pair<>(param, weight));
        }

        // Return a ValueFunction that applies all weighted parameters
        return (build, bI) -> {
            double total = 0.0;
            for (Pair<BuildParameter, Double> p : weightedParams) {
                // get function
                double paramValue = switch (p.first().parameter) {
                    case EFFECTIVE_HEALTH -> ValueFunctions.getEhpValue(build, bI);
                    case MAIN_ATTACK_DAMAGE -> ValueFunctions.getMainAttackValue(build, bI);
                    case SPELL_DAMAGE -> ValueFunctions.getSpellDamageValue(build, bI);
                    case IDENTIFICATION -> build.getIdentification(p.first().identification);
                };
                total += paramValue * p.second(); // weight values based on percent
            }
            return total;
        };
    }
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();

        sb.append("Parameters{");
        for (BuildParameter param : buildParameters) {
            sb.append(param).append(", ");
        }
        if (!buildParameters.isEmpty()) {
            sb.setLength(sb.length() - 2); // remove last ", "
        }
        sb.append("}");

        return sb.toString();
    }

}
