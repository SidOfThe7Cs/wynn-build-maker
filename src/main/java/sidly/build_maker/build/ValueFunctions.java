package sidly.build_maker.build;

public class ValueFunctions {

    public static final int MANUAL_ASSIGN_LIMIT = 250;

    public static double getEhpValue(Build build) {
        if (build.manualAssigned.totalPositive() > MANUAL_ASSIGN_LIMIT) {
            return 0;
        }
        return build.calculateEhp();
    }

    public static double getMainAttackValue(Build build) {
        if (build.manualAssigned.totalPositive() > MANUAL_ASSIGN_LIMIT) {
            return 0;
        }
        return 1; // TODO
    }

    public static double getSpellDamageValue(Build build) {
        if (build.manualAssigned.totalPositive() > MANUAL_ASSIGN_LIMIT) {
            return 0;
        }
        return 1; // TODO
    }
}
