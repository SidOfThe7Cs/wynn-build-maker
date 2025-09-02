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

    public int total() {
        return strength + dexterity + intelligence + defence + agility;
    }
}
