package sidly.build_maker;

public class SkillPoints {

    public int strength = 0;
    public int dexterity = 0;
    public int intelligence = 0;
    public int defence = 0;
    public int agility = 0;

    public SkillPoints() {}

    public SkillPoints(int strength, int dexterity, int intelligence, int defence, int agility) {
        this.strength = strength;
        this.dexterity = dexterity;
        this.intelligence = intelligence;
        this.defence = defence;
        this.agility = agility;
    }

    public SkillPoints(SkillPoints sp) {
        this.strength = sp.strength;
        this.dexterity = sp.dexterity;
        this.intelligence = sp.intelligence;
        this.defence = sp.defence;
        this.agility = sp.agility;
    }

    public void add(SkillPoints sp) {
        this.strength += sp.strength;
        this.dexterity += sp.dexterity;
        this.intelligence += sp.intelligence;
        this.defence += sp.defence;
        this.agility += sp.agility;
    }

    public void subtract(SkillPoints sp) {
        this.strength -= sp.strength;
        this.dexterity -= sp.dexterity;
        this.intelligence -= sp.intelligence;
        this.defence -= sp.defence;
        this.agility -= sp.agility;
    }

    public int total() {
        return strength + dexterity + intelligence + defence + agility;
    }

    public int totalPositive() {
        return Math.max(0, strength)
                + Math.max(0, dexterity)
                + Math.max(0, intelligence)
                + Math.max(0, defence)
                + Math.max(0, agility);
    }

    @Override
    public String toString() {
        return "SkillPoints{" +
                "strength=" + strength +
                ", dexterity=" + dexterity +
                ", intelligence=" + intelligence +
                ", defence=" + defence +
                ", agility=" + agility +
                '}';
    }


    // subtract b from a
    public static SkillPoints subtract (SkillPoints a, SkillPoints b) {
        return new SkillPoints(
                a.strength - b.strength,
                a.dexterity - b.dexterity,
                a.intelligence - b.intelligence,
                a.defence - b.defence,
                a.agility - b.agility
        );
    }

    public static SkillPoints add (SkillPoints a, SkillPoints b) {
        return new SkillPoints(
                a.strength + b.strength,
                a.dexterity + b.dexterity,
                a.intelligence + b.intelligence,
                a.defence + b.defence,
                a.agility + b.agility
        );
    }
}
