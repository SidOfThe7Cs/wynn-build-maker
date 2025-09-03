package sidly.build_maker.UI;

import sidly.build_maker.enums.Identification;

public class BuildParameter {
    Parameter parameter;
    Identification identification = null;
    ParameterSubOption subOption;
    int value;

    public BuildParameter(Parameter parameter, Identification identification, ParameterSubOption subOption, int value) {
        this.parameter = parameter;
        this.identification = identification;
        this.subOption = subOption;
        this.value = value;
    }

    public BuildParameter(Parameter parameter, ParameterSubOption subOption, int value) {
        this.parameter = parameter;
        this.subOption = subOption;
        this.value = value;
    }

    @Override
    public String toString() {
        return parameter.name() + " " + identification + " " + subOption + " " + value;
    }
}
