package sidly.build_maker.build;

import sidly.build_maker.UI.Parameter;
import sidly.build_maker.UI.ParameterSubOption;
import sidly.build_maker.enums.Identification;

import java.util.Objects;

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
        if (subOption == ParameterSubOption.MAXIMIZE) {
            value *= multiplier;
        }
    }

    public double getValue(Build build, BuildInfo bI) {
        return switch (parameter) {
            case EFFECTIVE_HEALTH -> ValueFunctions.getEhpValue(build, bI);
            case MAIN_ATTACK_DAMAGE -> ValueFunctions.getMainAttackValue(build, bI);
            case SPELL_DAMAGE -> ValueFunctions.getSpellDamageValue(build, bI);
            case IDENTIFICATION -> build.getIdentification(identification);
            case MANA_SUSTAIN -> build.getManaSustain(bI.getManaSustainInfo());
            case HEALING -> build.getHealing(bI.isFluidHealingNode());
        };
    }

    public String getName() {
        if (parameter == Parameter.IDENTIFICATION) {
            return identification.name();
        } else {
            return parameter.name();
        }
    }

    @Override
    public String toString() {
        return getName() + " " + subOption + " " + value;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof BuildParameter other)) return false;
        return Objects.equals(parameter, other.parameter) &&
                Objects.equals(identification, other.identification) &&
                Objects.equals(subOption, other.subOption);
    }

    @Override
    public int hashCode() {
        return Objects.hash(parameter, identification, subOption);
    }


}
