package sidly.build_maker.build;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class DamageTypesRange {
    public Pair<Double, Double> neutral;
    public Pair<Double, Double> earth;
    public Pair<Double, Double> thunder;
    public Pair<Double, Double> water;
    public Pair<Double, Double> fire;
    public Pair<Double, Double> air;

    public DamageTypesRange(DamageTypesRange other) {
        this.neutral = other.neutral;
        this.earth = other.earth;
        this.thunder = other.thunder;
        this.water = other.water;
        this.fire = other.fire;
        this.air = other.air;
    }

    public DamageTypesRange(Pair<Double, Double> neutral, Pair<Double, Double> earth, Pair<Double, Double> thunder,
                            Pair<Double, Double> water, Pair<Double, Double> fire, Pair<Double, Double> air) {
        this.neutral = neutral;
        this.earth = earth;
        this.thunder = thunder;
        this.water = water;
        this.fire = fire;
        this.air = air;
    }

    public void multiplyBy(double value) {
        this.neutral = this.neutral.multiply(value);
        this.earth = this.earth.multiply(value);
        this.thunder = this.thunder.multiply(value);
        this.water = this.water.multiply(value);
        this.fire = this.fire.multiply(value);
        this.air = this.air.multiply(value);
    }

    public DamageTypesRange applyAbilityConversion(DamageTypes abilityPercents) {
        List<Pair<Double, Double>> weapon = List.of(this.neutral, this.earth, this.thunder, this.water, this.fire, this.air);

        double[] ability = {abilityPercents.neutral, abilityPercents.earth, abilityPercents.thunder,
                abilityPercents.water, abilityPercents.fire, abilityPercents.air};
        List<Pair<Double, Double>> result = Arrays.asList(new Pair<>(0.0, 0.0), new Pair<>(0.0, 0.0), new Pair<>(0.0, 0.0),
                new Pair<>(0.0, 0.0), new Pair<>(0.0, 0.0), new Pair<>(0.0, 0.0)); // accumulate each target element

        for (int wb = 0; wb < 6; wb++) {
            // multiply every base times neutral and put it in the same element as base
            result.set(wb, result.get(wb).add(weapon.get(wb).multiply(ability[0] / 100.0)));

            // for each ability scaling multiplier except neutral
            for (int as = 1; as < 6; as++) {
                result.set(as, result.get(as).add(weapon.get(wb).multiply(ability[as] / 100.0)));
            }
        }


        return new DamageTypesRange(result.get(0), result.get(1), result.get(2), result.get(3), result.get(4), result.get(5));
    }

    public void applyPercentIds(double main, double elemental, DamageTypes elements) {
        this.neutral = this.neutral.multiply(1 + (main + elements.neutral) / 100.0);
        this.earth   = this.earth.multiply(1 + (main + elemental + elements.earth)   / 100.0);
        this.thunder = this.thunder.multiply(1 + (main + elemental + elements.thunder) / 100.0);
        this.water   = this.water.multiply(1 + (main + elemental + elements.water)   / 100.0);
        this.fire    = this.fire.multiply(1 + (main + elemental + elements.fire)     / 100.0);
        this.air     = this.air.multiply(1 + (main + elemental + elements.air)       / 100.0);
    }

    public void applyRawSpell(double rawSpell) {
        double totalBase = getTotal();
        if (totalBase == 0) return;

        this.neutral = this.neutral.add(this.neutral.divide(totalBase).multiply(rawSpell));
        this.earth   = this.earth.add(this.earth.divide(totalBase).multiply(rawSpell));
        this.thunder = this.thunder.add(this.thunder.divide(totalBase).multiply(rawSpell));
        this.water   = this.water.add(this.water.divide(totalBase).multiply(rawSpell));
        this.fire    = this.fire.add(this.fire.divide(totalBase).multiply(rawSpell));
        this.air     = this.air.add(this.air.divide(totalBase).multiply(rawSpell));
    }

    public void applyRawElemental(double rawElemental) {
        double totalElemental = earth.getAverage() + thunder.getAverage() + water.getAverage() + fire.getAverage() + air.getAverage();
        if (totalElemental == 0) return;

        this.earth   = this.earth.add(this.earth.divide(totalElemental).multiply(rawElemental));
        this.thunder = this.thunder.add(this.thunder.divide(totalElemental).multiply(rawElemental));
        this.water   = this.water.add(this.water.divide(totalElemental).multiply(rawElemental));
        this.fire    = this.fire.add(this.fire.divide(totalElemental).multiply(rawElemental));
        this.air     = this.air.add(this.air.divide(totalElemental).multiply(rawElemental));
    }

    public void applyRawIds(DamageTypes rawIds, double totalSpellScaling) {
        if (this.earth.second() > 0) this.earth = earth.add(rawIds.earth * totalSpellScaling / 100);
        if (this.thunder.second() > 0) this.thunder = thunder.add(rawIds.thunder * totalSpellScaling / 100);
        if (this.water.second() > 0) this.water = water.add(rawIds.water * totalSpellScaling / 100);
        if (this.fire.second() > 0) this.fire = fire.add(rawIds.fire * totalSpellScaling / 100);
        if (this.air.second() > 0) this.air = air.add(rawIds.air * totalSpellScaling / 100);
    }

    public double getTotal() {
        return (neutral.getAverage() + earth.getAverage() + thunder.getAverage() + water.getAverage() + fire.getAverage() + air.getAverage());
    }

    public DamageTypes getAverage() {
        return new DamageTypes(
                neutral.getAverage(),
                earth.getAverage(),
                thunder.getAverage(),
                water.getAverage(),
                fire.getAverage(),
                air.getAverage()
        );
    }

    @Override
    public String toString() {
        // ANSI color codes
        final String ORANGE = "\u001B[38;5;214m";
        final String GREEN  = "\u001B[38;5;82m";
        final String YELLOW = "\u001B[38;5;226m";
        final String BLUE   = "\u001B[34m";
        final String RED    = "\u001B[31m";
        final String WHITE  = "\u001B[37m";
        final String RESET  = "\u001B[0m";

        return ORANGE + String.format("%.2f-%.2f", neutral.first(), neutral.second()) + RESET + " " +
                GREEN  + String.format("%.2f-%.2f", earth.first(), earth.second())     + RESET + " " +
                YELLOW + String.format("%.2f-%.2f", thunder.first(), thunder.second()) + RESET + " " +
                BLUE   + String.format("%.2f-%.2f", water.first(), water.second())     + RESET + " " +
                RED    + String.format("%.2f-%.2f", fire.first(), fire.second())       + RESET + " " +
                WHITE  + String.format("%.2f-%.2f", air.first(), air.second())         + RESET;
    }

}
