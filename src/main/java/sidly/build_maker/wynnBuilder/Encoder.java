package sidly.build_maker.wynnBuilder;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import sidly.build_maker.DatabaseSaver;
import sidly.build_maker.FormatUtils;
import sidly.build_maker.WynnItem;
import sidly.build_maker.build.Build;
import sidly.build_maker.build.SkillPoints;
import sidly.build_maker.enums.ItemType;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.*;
import java.util.stream.Collectors;

public class Encoder {
    private static Map<String, Integer> idMap;
    private static final String version = "2.1.3.4";
    private static final List<Integer> powderableItemIndexes = List.of(0, 1, 2, 3, 8);

    public static String encodeBuild(Build build) {
        BitVector buildVec = new BitVector();

        // Step 1: append legacy/binary flag (6 bits)
        int legacyFlag = 12; // always 12 for binary encoding per spec
        buildVec.append(legacyFlag, 6);

        int versionIndex = WYNN_VERSIONS.indexOf(version);
        if (versionIndex == -1) throw new IllegalArgumentException("Unknown version: " + version);
        buildVec.append(versionIndex, ENC.VERSION_BITLEN);

        List<WynnItem> equipment = new ArrayList<>();
        equipment.add(build.getHelmet());
        equipment.add(build.getChestplate());
        equipment.add(build.getLeggings());
        equipment.add(build.getBoots());
        equipment.add(build.getRing1());
        equipment.add(build.getRing2());
        equipment.add(build.getBracelet());
        equipment.add(build.getNecklace());
        equipment.add(build.getWeapon()); // wynnbuilder requires this order with weapon last


        for (int i = 0; i < equipment.size(); i++) {
            WynnItem item = equipment.get(i);

            // Always encode NORMAL for now
            buildVec.append(ENC.EQUIPMENT_KIND.NORMAL, ENC.EQUIPMENT_KIND.BITLEN);

            // Encode the item ID + 1
            int itemId;
            if (item == null) {
                itemId = 0;
            } else {
                String itemName = FormatUtils.removeNonAscii(item.name).toLowerCase();
                Integer id = idMap.get(itemName);
                if (id == null) {
                    itemId = 0;
                    System.err.println("Error: internal name not found: " + itemName);
                } else {
                    itemId = id + 1;
                }
            }
            buildVec.append(itemId, ENC.ITEM_ID_BITLEN);

            // Powder flag
            if (powderableItemIndexes.contains(i)) {
                int powderFlag = false ? ENC.EQUIPMENT_POWDERS_FLAG.HAS_POWDERS
                        : ENC.EQUIPMENT_POWDERS_FLAG.NO_POWDERS;
                buildVec.append(powderFlag, ENC.EQUIPMENT_POWDERS_FLAG.BITLEN);

                /*
                // Encode powders if present
                if (item.hasPowders()) {
                    for (Powder powder : item.getPowders()) {
                        int pid = powder.getElement() * powder.getNumTiers() + (powder.getTier() - 1);
                        int powderBitlen = (int) Math.ceil(Math.log(powder.getMaxPid() + 1) / Math.log(2));
                        buildVec.append(pid, powderBitlen);
                    }
                }

                 */
            }
        }

        // tomes
        int tomeFlag = (false) ? ENC.TOMES_FLAG.HAS_TOMES : ENC.TOMES_FLAG.NO_TOMES; // change false to function that returns boolean if build has tomes or not
        buildVec.append(tomeFlag, ENC.TOMES_FLAG.BITLEN);

        // skillpoints
        encodeSkillPoints(buildVec, build);

        // level
        buildVec.append(ENC.LEVEL_FLAG.OTHER, ENC.LEVEL_FLAG.BITLEN);
        buildVec.append(build.getLevel(), 7); // length is dynamic

        buildVec.append(0, 1); // NO_ASPECTS

        // 76 ability nodes in shaman tree rn // 79 in warrior TODO
        for (int i = 0; i < 79; i++) {
            buildVec.append(0, 1);
        }

        return buildVec.toB64();
    }

    public static void encodeSkillPoints(BitVector buildVec, Build build) {

        SkillPoints minReqSpToAssign = build.getSkillPointReqs();    // automatic calculated values
        SkillPoints userSP = build.getAllSkillPoints();    // current user values

        if (build.getManualAssigned().equals(minReqSpToAssign)) {
            buildVec.append(ENC.SP_FLAG.AUTOMATIC, ENC.SP_FLAG.BITLEN);
            return;
        } else buildVec.append(ENC.SP_FLAG.ASSIGNED, ENC.SP_FLAG.BITLEN);

        int[] userElements = new int[] {
                userSP.strength,
                userSP.dexterity,
                userSP.intelligence,
                userSP.defence,
                userSP.agility
        };

        int[] autoElements = new int[] {
                minReqSpToAssign.strength,
                minReqSpToAssign.dexterity,
                minReqSpToAssign.intelligence,
                minReqSpToAssign.defence,
                minReqSpToAssign.agility
        };

        for (int i = 0; i < userElements.length; i++) {
            boolean assigned = userElements[i] != autoElements[i];

            if (assigned) {
                buildVec.append(ENC.SP_ELEMENT_FLAG.ELEMENT_ASSIGNED, ENC.SP_ELEMENT_FLAG.BITLEN);
                int value = userElements[i] & 0xFFF;
                buildVec.append(value, ENC.MAX_SP_BITLEN);
            } else buildVec.append(ENC.SP_ELEMENT_FLAG.ELEMENT_UNASSIGNED, ENC.SP_ELEMENT_FLAG.BITLEN);
        }
    }



    // Placeholder methods — implement these according to your project
    private static int getEquipmentKind(WynnItem item) {
        // TODO add suppport for crafteds
        return ENC.EQUIPMENT_KIND.NORMAL;
    }

    private static final List<String> WYNN_VERSIONS = List.of(
            "2.0.1.1",
            "2.0.1.2",
            "2.0.2.1",
            "2.0.2.3",
            "2.0.3.1",
            "2.0.4.1",
            "2.0.4.3",
            "2.0.4.4",
            "2.1.0.0",
            "2.1.0.1",
            "2.1.1.0",
            "2.1.1.1",
            "2.1.1.2",
            "2.1.1.3",
            "2.1.1.4",
            "2.1.1.5",
            "2.1.1.6",
            "2.1.1.7",
            "2.1.2.0",
            "2.1.3.0",
            "2.1.3.4"
    );

    public static void fetchItemIdsFromGithub() {

        String url = "https://raw.githubusercontent.com/wynnbuilder/wynnbuilder.github.io/master/compress.json";

        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .GET()
                .build();

        HttpResponse<String> response;
        try {
            response = client.send(request, HttpResponse.BodyHandlers.ofString());
        } catch (IOException | InterruptedException e) {
            e.printStackTrace();
            return;
        }

        if (response.statusCode() == 200) {
            String json = response.body();

            // Parse JSON with Gson
            Gson gson = new Gson();
            JsonObject root = gson.fromJson(json, JsonObject.class);

            JsonArray items = root.getAsJsonArray("items");
            if (items == null) throw new RuntimeException("No 'items' array found in JSON.");

            // Build displayName -> id map
            Map<String, Integer> displayNameToId = new HashMap<>();
            for (JsonElement e : items) {
                JsonObject item = e.getAsJsonObject();
                if (!item.has("remapID")) { // ignore remapped/alias items
                    String displayName = item.has("displayName") ? item.get("displayName").getAsString() : item.get("name").getAsString();
                    displayName = FormatUtils.removeNonAscii(displayName).toLowerCase();
                    int id = item.get("id").getAsInt();
                    displayNameToId.put(displayName, id);
                }
            }

            idMap = displayNameToId;
        } else {
            System.out.println("Failed to fetch: " + response.statusCode());
        }
    }

    public static void getNewItems(Map<String, WynnItem> currentItems) {
        Map<String, WynnItem> itemsCopy = new HashMap<>(currentItems) {};
        Set<String> existingItems = new HashSet<>();
        String url = "https://raw.githubusercontent.com/wynnbuilder/wynnbuilder.github.io/master/compress.json";

        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .GET()
                .build();

        HttpResponse<String> response;
        try {
            response = client.send(request, HttpResponse.BodyHandlers.ofString());
        } catch (IOException | InterruptedException e) {
            e.printStackTrace();
            return;
        }

        if (response.statusCode() == 200) {
            String json = response.body();

            // Parse JSON with Gson
            Gson gson = new Gson();
            JsonObject root = gson.fromJson(json, JsonObject.class);

            JsonArray items = root.getAsJsonArray("items");
            if (items == null) throw new RuntimeException("No 'items' array found in JSON.");
            for (JsonElement e : items) {
                JsonObject item = e.getAsJsonObject();
                if (!item.has("remapID")) { // ignore remapped/alias items
                    String displayName = item.has("displayName") ? item.get("displayName").getAsString() : item.get("name").getAsString();
                    displayName = FormatUtils.removeNonAscii(displayName).toLowerCase();

                    for (Map.Entry<String, WynnItem> entry : itemsCopy.entrySet()) {
                        String cleanedName = entry.getValue().name != null ? FormatUtils.removeNonAscii(entry.getValue().name) : null;
                        String cleanedKey = FormatUtils.removeNonAscii(entry.getKey());
                        String cleanedInternal = entry.getValue().internalName != null ? FormatUtils.removeNonAscii(entry.getValue().internalName) : null;

                        if ((cleanedName != null && cleanedName.equalsIgnoreCase(displayName)) || cleanedKey.equalsIgnoreCase(displayName) || (cleanedInternal != null && cleanedInternal.equalsIgnoreCase(displayName))) {
                            existingItems.add(entry.getKey());
                        }
                    }

                }
            }


            itemsCopy.keySet().removeAll(existingItems);
            itemsCopy = itemsCopy.entrySet().stream()
                    .filter(e -> e.getValue().type == ItemType.ARMOUR
                            || e.getValue().type == ItemType.ACCESSORY)
                    .collect(Collectors.toMap(
                            Map.Entry::getKey,
                            Map.Entry::getValue
                    ));

            System.out.println(itemsCopy.keySet());

        }
    }
}

