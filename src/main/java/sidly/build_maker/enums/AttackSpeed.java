package sidly.build_maker.enums;

public enum AttackSpeed {
    SUPER_SLOW(0.51),
    VERY_SLOW(0.83),
    SLOW(1.5),
    NORMAL(2.05),
    FAST(2.5),
    VERY_FAST(3.1),
    SUPER_FAST(4.3),
    UNKNOWN(0);

    private final double hitsPerSeconds;

    public double getHitsPerSeconds() {
        return hitsPerSeconds;
    }

    AttackSpeed(double hps) {
        this.hitsPerSeconds = hps;
    }

    public AttackSpeed applyAttackSpeedIdentification(int identification) {
        int newIndex = this.ordinal() + identification;

        // Clamp between SUPER_SLOW and SUPER_FAST
        int minIndex = AttackSpeed.SUPER_SLOW.ordinal();
        int maxIndex = AttackSpeed.SUPER_FAST.ordinal();

        if (newIndex < minIndex) newIndex = minIndex;
        if (newIndex > maxIndex) newIndex = maxIndex;

        return AttackSpeed.values()[newIndex];
    }

}
