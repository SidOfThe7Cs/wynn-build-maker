package sidly.build_maker.build;

import sidly.build_maker.UI.Parameter;
import sidly.build_maker.UI.ParameterSubOption;
import sidly.build_maker.enums.Identification;

public class BuildParameter {
    public Parameter parameter;
    public Identification identification = null;
    public ParameterSubOption subOption;
    public double value;

    public BuildParameter(Parameter parameter, Identification identification, ParameterSubOption subOption, double value) {
        this.parameter = parameter;
        this.identification = identification;
        this.subOption = subOption;
        this.value = value;
    }

    public BuildParameter(Parameter parameter, ParameterSubOption subOption, double value) {
        this.parameter = parameter;
        this.subOption = subOption;
        this.value = value;
    }

    public void multiplyPercent(double multiplier) {
        if (subOption == ParameterSubOption.MAXIMIZE_PERCENT) {
            value *= multiplier;
        }
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();

        if (parameter == Parameter.IDENTIFICATION) {
            sb.append(identification);
        } else {
            sb.append(parameter.name());
        }
        sb.append(" ").append(subOption);
        sb.append(" ").append(String.format("%.2f", value)).append("%");

        return sb.toString();
    }

}
