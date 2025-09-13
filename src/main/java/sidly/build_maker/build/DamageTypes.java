package sidly.build_maker.build;

public class DamageTypes {
    public double neutral;
    public double earth;
    public double thunder;
    public double water;
    public double fire;
    public double air;

    public DamageTypes(DamageTypes other) {
        this.neutral = other.neutral;
        this.earth = other.earth;
        this.thunder = other.thunder;
        this.water = other.water;
        this.fire = other.fire;
        this.air = other.air;
    }

    public DamageTypes(double neutral, double earth, double thunder, double water, double fire, double air) {
        this.neutral = neutral;
        this.earth = earth;
        this.thunder = thunder;
        this.water = water;
        this.fire = fire;
        this.air = air;
    }

    public double getTotal() {
        return (neutral + earth + thunder + water + fire + air);
    }

    @Override
    public String toString() {
        return neutral + " " + earth + " " + thunder + " " + water + " " + fire + " " + air;
    }

    public boolean isEmpty() {
        return this.neutral == 0 && this.earth == 0 && this.thunder == 0 && this.water == 0 && this.fire == 0 && this.air == 0;
    }
}
