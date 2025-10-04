package sidly.build_maker.build;

import sidly.build_maker.enums.Identification;

public class ManaSustainInfo {
    private final int baseCost;
    private final int manaStealEffectiveness;
    private final int msBetweenCasts;
    private final int spellNumber;

    public ManaSustainInfo(int baseCost, int manaStealEffectiveness, int msBetweenCasts, int spellNumber) {
        this.baseCost = baseCost;
        this.manaStealEffectiveness = manaStealEffectiveness;
        this.msBetweenCasts = msBetweenCasts;
        this.spellNumber = spellNumber;
    }

    public Identification getFlatCostId() {
        return switch (spellNumber) {
            case 1 -> Identification.RAW_FIRST_SPELL_COST;
            case 2 -> Identification.RAW_SECOND_SPELL_COST;
            case 3 -> Identification.RAW_THIRD_SPELL_COST;
            case 4 -> Identification.RAW_FOURTH_SPELL_COST;
            default -> Identification.UNKNOWN;
        };
    }

    public Identification getPercentCostId() {
        return switch (spellNumber) {
            case 1 -> Identification.FIRST_SPELL_COST;
            case 2 -> Identification.SECOND_SPELL_COST;
            case 3 -> Identification.THIRD_SPELL_COST;
            case 4 -> Identification.FOURTH_SPELL_COST;
            default -> Identification.UNKNOWN;
        };
    }

    public double getSustain(int flatCR, int percentCR, SkillPoints sp, int mr, int ms) {
        double percentCostReduction = (percentCR * -1) + sp.getSpellCostReduction();
        double multiplier = Math.max(((100.0 - percentCostReduction) / 100.0), 0.0);
        double manaCostPerCast = (double)(baseCost - flatCR) * multiplier;
        double manaCostPerSecond = manaCostPerCast * (1.0 / (msBetweenCasts / 1000.0));

        double manaRegenPerSecond = (mr / 5.0) + (ms / 3.0 * (manaStealEffectiveness / 100.0));
        double result = manaRegenPerSecond / manaCostPerSecond * 100;

        if (false) {
            System.out.println("=== Spell Mana Cost & Regen Debug ===");
            System.out.println("msBetweenCasts: " + msBetweenCasts);
            System.out.println("baseCost: " + baseCost);
            System.out.println("manaStealEffectiveness: " + manaStealEffectiveness);
            System.out.println("mr: " + mr);
            System.out.println("ms: " + ms);
            System.out.println("flatCR: " + flatCR);
            System.out.println("percentCR: " + percentCR);
            System.out.println("spellCostReduction from intel: " + sp.getSpellCostReduction());
            System.out.println("percentCostReduction (total): " + percentCostReduction);
            System.out.println("multiplier: " + multiplier);
            System.out.println("manaCostPerCast: " + manaCostPerCast);
            System.out.println("manaCostPerSecond: " + manaCostPerSecond);
            System.out.println("manaRegenPerSecond: " + manaRegenPerSecond);
            System.out.println("result: " + result);
            System.out.println("=====================================");
        }

        return result;
    }
}
