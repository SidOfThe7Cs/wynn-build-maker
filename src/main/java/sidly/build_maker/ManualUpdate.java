package sidly.build_maker;

import sidly.build_maker.build.Pair;
import sidly.build_maker.enums.EnumUtils;
import sidly.build_maker.enums.Identification;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ManualUpdate {
    public static void applyUpdate(Map<String, WynnItem> db) {
        InputStream is = ManualUpdate.class.getClassLoader().getResourceAsStream("nov17-2025-update.txt");

        if (is == null) {
            throw new IllegalStateException("Could not load update file from resources!");
        }

        try {
            String content = new String(is.readAllBytes(), StandardCharsets.UTF_8);

            Pattern pattern = Pattern.compile(
                    "Rebalanced\\s+([^\\[]+).*?\\R(.*?)(?=Rebalanced\\s+|$)",
                    Pattern.DOTALL
            );

            Matcher matcher = pattern.matcher(content);

            Map<String, String> itemsWithChanges = new LinkedHashMap<>();

            while (matcher.find()) {
                String itemName = matcher.group(1).trim().replace("’", "'").replace("‘", "'");
                String changes = matcher.group(2).trim();

                itemsWithChanges.put(itemName, changes);
            }

            applyChanges(itemsWithChanges, db);

        } catch (IOException e) {
            throw new RuntimeException(e);
        }

    }

    private static Map<String, Pair<Integer, Integer>> parseChanges(String changes) {
        Map<String, Pair<Integer, Integer>> map = new LinkedHashMap<>();

        // Supports:
        //  - with or without %
        //  - negative values
        //  - integers only
        Pattern linePattern = Pattern.compile(
                "^([^:]+):\\s*([-+]?\\d+)%?\\s*->\\s*([-+]?\\d+)%?$",
                Pattern.MULTILINE
        );

        Matcher matcher = linePattern.matcher(changes);

        while (matcher.find()) {
            String name = matcher.group(1).trim();
            int oldValue = Integer.parseInt(matcher.group(2));
            int newValue = Integer.parseInt(matcher.group(3));

            map.put(name, new Pair<>(oldValue, newValue));
        }

        return map;
    }


    private static void applyChanges(Map<String, String> itemsWithChanges, Map<String, WynnItem> db) {
        changlodIdRemap.put("DEFENSE_POINTS", Identification.RAW_DEFENCE);
        changlodIdRemap.put("AGILITY_POINTS", Identification.RAW_AGILITY);
        changlodIdRemap.put("INTELLIGENCE_POINTS", Identification.RAW_INTELLIGENCE);
        changlodIdRemap.put("INTELLIGENCE", Identification.RAW_INTELLIGENCE);
        changlodIdRemap.put("DEXTERITY_POINTS", Identification.RAW_DEXTERITY);
        changlodIdRemap.put("HEALTH", Identification.BASE_HEALTH);
        changlodIdRemap.put("HEALTH_BONUS", Identification.RAW_HEALTH);
        changlodIdRemap.put("STRENGTH_POINTS", Identification.RAW_STRENGTH);
        changlodIdRemap.put("ATTACK_SPEED", Identification.RAW_ATTACK_SPEED);
        changlodIdRemap.put("RAW_MAIN_ATTACK_ELEMENTAL_DAMAGE", Identification.RAW_ELEMENTAL_MAIN_ATTACK_DAMAGE);
        changlodIdRemap.put("MANA_REGENERATION", Identification.MANA_REGEN);
        changlodIdRemap.put("EARTH_DEFENSE", Identification.EARTH_DEFENCE);
        changlodIdRemap.put("THUNDER_DEFENSE", Identification.THUNDER_DEFENCE);
        changlodIdRemap.put("LOOT", Identification.LOOT_BONUS);
        changlodIdRemap.put("MAX_MANA", Identification.RAW_MAX_MANA);
        changlodIdRemap.put("RAW_HEALTH_REGENERATION", Identification.HEALTH_REGEN_RAW);
        changlodIdRemap.put("XP", Identification.XP_BONUS);
        changlodIdRemap.put("WATER_DEFENSE", Identification.WATER_DEFENCE);
        changlodIdRemap.put("FIRE_DEFENSE", Identification.FIRE_DEFENCE);
        changlodIdRemap.put("AIR_DEFENSE", Identification.AIR_DEFENCE);
        changlodIdRemap.put("HEALTH_REGENERATION", Identification.HEALTH_REGEN);
        changlodIdRemap.put("ELEMENTAL_DEFENSE", Identification.ELEMENTAL_DEFENCE);

        // for every item with changes
        for (Map.Entry<String, String> entry : itemsWithChanges.entrySet()) {
            String itemName = entry.getKey();

            /*
            if (itemName.startsWith("Favi")) {
                for (int i = 0; i < itemName.length(); ) {
                    int codePoint = itemName.codePointAt(i);

                    // Print as Unicode escape
                    if (codePoint <= 0xFFFF) {
                        System.out.printf("\\u%04X %c%n", codePoint, codePoint);
                    } else {
                        // For characters outside BMP (like emoji)
                        System.out.printf("\\u%04X\\u%04X%n",
                                Character.highSurrogate(codePoint),
                                Character.lowSurrogate(codePoint));
                    }

                    // Advance i by 1 for BMP chars, 2 for surrogate pairs
                    i += Character.charCount(codePoint);
                }
            }

             */

            WynnItem item = db.get(itemName);
            if (item == null) {
                System.out.println("failed to get item: " + itemName);
                continue;
            }

            Map<String, Pair<Integer, Integer>> itemChanges = parseChanges(entry.getValue());
            // for every change to that item
            for (Map.Entry<String, Pair<Integer, Integer>> changeEntry : itemChanges.entrySet()) {
                String idName = EnumUtils.enumify(changeEntry.getKey());
                if (idName.endsWith("_BONUS") && !idName.startsWith("HEALTH")) {
                    idName = idName.substring(0, idName.length() - "_BONUS".length());
                }

                if (idName.endsWith("_REQUIREMENT")) {
                    continue;
                }

                try {
                    Identification identification = changlodIdRemap.get(idName);
                    if (identification == null) identification = Identification.valueOf(idName);

                    if (identification.name().endsWith("_DEFENCE")) {
                        continue;
                    }

                    WynnItem.IdentificationData identificationData = item.identifications.get(identification);
                    Pair<Integer, Integer> newIdentificationData = changeEntry.getValue();

                    WynnItem.IdentificationData newId = new WynnItem.IdentificationData((int)(newIdentificationData.second() * 0.3), newIdentificationData.second(), (int)(newIdentificationData.second() * 1.3));
                    // id was added
                    if (identificationData == null && newIdentificationData.first() == 0) {
                        item.identifications.put(identification, newId);
                    }
                    // id was removes
                    else if (identificationData != null && newIdentificationData.second() == 0) {
                        item.identifications.remove(identification);
                    }
                    // id was changed
                    else if (identificationData != null && identificationData.getRaw() == newIdentificationData.first()) {
                        item.identifications.put(identification, newId);
                    }
                    else if (identification == Identification.BASE_HEALTH) {
                        if (item.base != null) item.base.put(Identification.BASE_HEALTH, newId);
                    }
                    else System.err.println("id replacement failed: " + itemName + " " + identification + " old data: " + identificationData + " new raw: " + newIdentificationData.second() + " old raw: " + newIdentificationData.first());

                } catch (IllegalArgumentException e) {
                    System.out.println("couldnt get id with name: " + idName);
                }
            }

        }
    }

    private static Map<String, Identification> changlodIdRemap = new HashMap<>();

}
