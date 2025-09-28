package sidly.build_maker.build;

import sidly.build_maker.WynnItem;
import sidly.build_maker.enums.AttackSpeed;
import sidly.build_maker.enums.Identification;

public class ValueFunctions {
    // this number kills build early if they are over this sp req so if a pair of 2/3/4/etc items requires more than this many skill points it dies instantly
    public static final int MANUAL_ASSIGN_LIMIT = 1200; // very big will not do anything rn

    public static double getEhpValue(Build build, BuildInfo bI) {
        if (build.getManualAssigned().totalPositive() > MANUAL_ASSIGN_LIMIT) {
            return 0;
        }
        return build.calculateEhp();
    }

    public static double getMainAttackValue(Build build, BuildInfo bI) {
        if (build.getManualAssigned().totalPositive() > MANUAL_ASSIGN_LIMIT) {
            return 0;
        }

        DamageTypesRange weaponDmgTypes = bI.getBuild().getWeaponDmgTypes();
        SkillPoints skillpoints = build.getAllSkillPoints();

        DamageTypesRange damages = weaponDmgTypes; // apply scaling here if i care

        int spellPercent = build.getIdentification(Identification.DAMAGE) + build.getIdentification(Identification.MAIN_ATTACK_DAMAGE);
        int rawSpell = build.getIdentification(Identification.RAW_DAMAGE) + build.getIdentification(Identification.RAW_MAIN_ATTACK_DAMAGE);
        int elementalPercent = build.getIdentification(Identification.ELEMENTAL_DAMAGE) + build.getIdentification(Identification.ELEMENTAL_MAIN_ATTACK_DAMAGE);
        int rawElemental = build.getIdentification(Identification.RAW_ELEMENTAL_DAMAGE) + build.getIdentification(Identification.RAW_ELEMENTAL_MAIN_ATTACK_DAMAGE);
        DamageTypes elementPercents = build.getElementPercents(true);
        DamageTypes elementRaws = build.getElementRaws(true);

        // Apply % modifiers element-wise
        damages.applyPercentIds(spellPercent, elementalPercent, elementPercents);
        // apply raw
        damages.applyRawSpell(rawSpell);
        damages.applyRawElemental(rawElemental);
        damages.applyRawIds(elementRaws, 100);

        // apply strength and crits
        double dmgMulti = skillpoints.getStrengthPercentDamage();
        double critIncrease = (100.0 + build.getIdentification(Identification.CRITICAL_DAMAGE_BONUS)) * (skillpoints.getCritChance() / 100.0);

        //int attackSpeedId = build.getIdentification(Identification.RAW_ATTACK_SPEED);
        //AttackSpeed attkSpeed = bI.getBuild().getWeapon().attackSpeed.applyAttackSpeedIdentification(attackSpeedId);

        return damages.getAverage().getTotal() * (1 + (dmgMulti + critIncrease) / 100.0);// * attkSpeed.getHitsPerSeconds(); // dps because multiplied by attk speed

        //TODO user needs to manually assign attack speed as a min value

    }

    public static double getSpellDamageValue(Build build, BuildInfo bI) {
        if (build.getManualAssigned().totalPositive() > MANUAL_ASSIGN_LIMIT) {
            return 0;
        }

        DamageTypesRange weaponDmgTypes = bI.getBuild().getWeaponDmgTypes();
        //System.out.println(weaponDmgTypes + " base weapon");
        weaponDmgTypes.multiplyBy(bI.getBuild().getWeapon().attackSpeed.getHitsPerSeconds());
        //System.out.println(weaponDmgTypes + " multiplied by attc speed: " + bI.getBuild().getWeapon().attackSpeed.getHitsPerSeconds());
        DamageTypes abilityDmgTypes = bI.getAbilityDamageTypes();
        SkillPoints skillpoints = build.getAllSkillPoints();

        DamageTypesRange damages = weaponDmgTypes.applyAbilityConversion(abilityDmgTypes);

        //System.out.println(abilityDmgTypes);
        //System.out.println(damages);

        int spellPercent = build.getIdentification(Identification.DAMAGE) + build.getIdentification(Identification.SPELL_DAMAGE);
        int rawSpell = build.getIdentification(Identification.RAW_DAMAGE) + build.getIdentification(Identification.RAW_SPELL_DAMAGE);
        int elementalPercent = build.getIdentification(Identification.ELEMENTAL_DAMAGE) + build.getIdentification(Identification.ELEMENTAL_SPELL_DAMAGE);
        int rawElemental = build.getIdentification(Identification.RAW_ELEMENTAL_DAMAGE) + build.getIdentification(Identification.RAW_ELEMENTAL_SPELL_DAMAGE);
        DamageTypes elementPercents = build.getElementPercents(false);
        //System.out.println(elementPercents + " element percents from ids");
        DamageTypes elementRaws = build.getElementRaws(false);

        // Apply % modifiers element-wise
        damages.applyPercentIds(spellPercent, elementalPercent, elementPercents);
        //System.out.println(damages + " dmg after percents");
        // apply raw
        damages.applyRawSpell(rawSpell);
        damages.applyRawElemental(rawElemental);
        damages.applyRawIds(elementRaws, abilityDmgTypes.getTotal());
        //System.out.println(damages + " after raw");


        //System.out.println(damages.getAverage().getTotal() + " average non-crit no strength dmg");

        // apply strength and crits
        double dmgMulti = skillpoints.getStrengthPercentDamage();
        double critIncrease = (100.0 + build.getIdentification(Identification.CRITICAL_DAMAGE_BONUS)) * (skillpoints.getCritChance() / 100.0);
        return damages.getAverage().getTotal() * (1 + (dmgMulti + critIncrease) / 100.0);

    }
}
