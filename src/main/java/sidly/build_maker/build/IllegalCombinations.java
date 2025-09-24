package sidly.build_maker.build;

import java.util.List;
import java.util.Set;

public final class IllegalCombinations {

    private IllegalCombinations() {} // prevent instantiation

    // Each illegal combination is represented as a Set<String>
    public static final List<Set<String>> ILLEGAL_COMBINATIONS = List.of(
            Set.of(
                    "Abyss-Imbued Leggings",
                    "Boreal-Patterned Crown",
                    "Anima-Infused Cuirass",
                    "Chaos-Woven Greaves",
                    "Elysium-Engraved Aegis",
                    "Eden-Blessed Guards",
                    "Gaea-Hewn Boots",
                    "Hephaestus-Forged Sabatons",
                    "Obsidian-Framed Helmet",
                    "Twilight-Gilded Cloak",
                    "Infused Hive Relik",
                    "Infused Hive Wand",
                    "Infused Hive Spear",
                    "Infused Hive Dagger",
                    "Infused Hive Bow",
                    "Contrast",
                    "Prowess",
                    "Intensity"
            ),
            Set.of(
                    "Sparkling Visor",
                    "Insulated Plate Mail",
                    "Static-Charged Leggings",
                    "Thunderous Step",
                    "Bottled Thunderstorm",
                    "Lightning Flash"
            ),
            Set.of(
                    "Pride of the Aerie",
                    "Gale's Freedom",
                    "Turbine Greaves",
                    "Flashstep",
                    "Breezehands",
                    "Vortex Bracer"
            ),
            Set.of(
                    "Ambertoise Shell",
                    "Beetle Aegis",
                    "Elder Oak Roots",
                    "Humbark Moccasins",
                    "Subur Clip",
                    "Golemlus Core"
            ),
            Set.of(
                    "Whitecap Crown",
                    "Stillwater Blue",
                    "Trench Scourer",
                    "Silt of the Seafloor",
                    "Coral Ring",
                    "Moon Pool Circlet"
            ),
            Set.of(
                    "Sparkweaver",
                    "Soulflare",
                    "Cinderchain",
                    "Mantlewalkers",
                    "Clockwork",
                    "Dupliblaze"
            ),
            Set.of(
                    "Ornate Shadow Cowl",
                    "Ornate Shadow Garb",
                    "Ornate Shadow Cover",
                    "Ornate Shadow Cloud"
            ),
            Set.of(
                    "Dragon's Eye Bracelet",
                    "Draoi Fair",
                    "Renda Langit"
            )
    );

    public static boolean containsIllegalCombination(List<String> equipped) {
        for (Set<String> illegal : ILLEGAL_COMBINATIONS) {
            int count = 0;
            for (String equippedItem : equipped) {
                if (illegal.contains(equippedItem)) {
                    count++;
                }
            }
            // If at least 2 from the same illegal set are equipped, it's invalid
            if (count >= 2) {
                return true;
            }
        }
        return false;
    }
}
