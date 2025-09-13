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
}
