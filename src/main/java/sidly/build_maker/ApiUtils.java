package sidly.build_maker;

import com.google.gson.*;
import com.google.gson.reflect.TypeToken;
import sidly.build_maker.enums.*;

import java.io.IOException;
import java.lang.reflect.Type;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import sidly.build_maker.WynnItem.*;
import sidly.build_maker.enums.sub_types.*;

public class ApiUtils {
    public static final UnknownFieldTracker itemDataBaseUnknownFieldsTracker = new UnknownFieldTracker();
    public static Set<String> unknownEnumValues = new HashSet<>();

    public static Map<String, WynnItem> getItemDatabase() {
        try {

            HttpClient client = HttpClient.newHttpClient();
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create("https://api.wynncraft.com/v3/item/database?fullResult"))
                    .GET()
                    .build();
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            int status = response.statusCode();
            if (status != 200) {
                System.out.println("api had response " + status);
                return null;
            }

            String body = response.body().trim();
            if (!(body.startsWith("{") || body.startsWith("["))) {
                return null;
            }

            Gson customGson = new GsonBuilder()
                    .registerTypeAdapter(ItemType.class, (JsonDeserializer<ItemType>) (json, typeOfT, ctx) ->
                            EnumUtils.safeValueOf(ItemType.class, json.getAsString()))
                    .registerTypeAdapter(AttackSpeed.class, (JsonDeserializer<AttackSpeed>) (json, typeOfT, ctx) ->
                            EnumUtils.safeValueOf(AttackSpeed.class, json.getAsString()))
                    .registerTypeAdapter(Rarity.class, (JsonDeserializer<Rarity>) (json, typeOfT, ctx) ->
                            EnumUtils.safeValueOf(Rarity.class, json.getAsString()))
                    .registerTypeAdapter(Identification.class, (JsonDeserializer<Identification>)
                            (json, typeOfT, ctx) -> EnumUtils.safeValueOf(Identification.class, json.getAsString()))
                    // if an item has a set id instead of a range set all 3 values to the set value
                    .registerTypeAdapter(IdentificationData.class, (JsonDeserializer<IdentificationData>) (json, typeOfT, ctx) -> {
                        IdentificationData data = new IdentificationData();
                        if (json.isJsonObject()) {
                            JsonObject obj = json.getAsJsonObject();
                            data.setMin(obj.has("min") ? obj.get("min").getAsInt() : 0);
                            data.setMax(obj.has("max") ? obj.get("max").getAsInt() : 0);
                            data.setRaw(obj.has("raw") ? obj.get("raw").getAsInt() : 0);
                        } else if (json.isJsonPrimitive() && json.getAsJsonPrimitive().isNumber()) {
                            int value = json.getAsInt();
                            data.setMin(value);
                            data.setMax(value);
                            data.setRaw(value);
                        } else {
                            throw new JsonParseException("Unexpected JSON for IdentificationData: " + json);
                        }
                        return data;
                    })
                    // stupid icon stuff
                    .registerTypeAdapter(Icon.class, (JsonDeserializer<Icon>) (json, typeOfT, ctx) -> {
                        try {
                            Icon icon = new Icon();

                            if (json.isJsonPrimitive()) {
                                // icon is just a number or string, store it in value.asString
                                Icon.Value value = new Icon.Value();
                                value.asString = json.getAsString(); // works for number or string
                                icon.value = value;
                                return icon;
                            } else if (json.isJsonObject()) {
                                JsonObject obj = json.getAsJsonObject();

                                if (obj.has("format")) icon.format = obj.get("format").getAsString();

                                if (obj.has("value")) {
                                    JsonElement valueElem = obj.get("value");
                                    Icon.Value value = new Icon.Value();

                                    if (valueElem.isJsonPrimitive()) {
                                        value.asString = valueElem.getAsString();
                                    } else if (valueElem.isJsonObject()) {
                                        JsonObject valObj = valueElem.getAsJsonObject();
                                        if (valObj.has("id")) value.id = valObj.get("id").getAsString();
                                        if (valObj.has("name")) value.name = valObj.get("name").getAsString();
                                        if (valObj.has("customModelData")) {
                                            JsonElement cmdElem = valObj.get("customModelData");
                                            if (cmdElem.isJsonPrimitive() && cmdElem.getAsJsonPrimitive().isNumber()) {
                                                if (value.customModelData == null) value.customModelData = new Icon.Value.CustomModelData();
                                                value.customModelData.asNumber = cmdElem.getAsInt(); // store the number
                                            } else if (cmdElem.isJsonObject()) {
                                                value.customModelData = ctx.deserialize(cmdElem, Icon.Value.CustomModelData.class);
                                            } else {
                                                throw new JsonParseException("Unexpected JSON for customModelData: " + cmdElem);
                                            }
                                        }

                                    } else {
                                        throw new JsonParseException("Unexpected JSON for Icon.Value: " + valueElem);
                                    }

                                    icon.value = value;
                                }

                                return icon;
                            } else {
                                throw new JsonParseException("Unexpected JSON for Icon: " + json);
                            }
                        } catch (Exception e) {
                            // Print offending JSON
                            System.err.println("Failed to parse Icon JSON: " + json);
                            e.printStackTrace();
                            // Rethrow to let Gson know parsing failed
                            throw new JsonParseException(e);
                        }
                    })
                    // coors are array map it to my class assume always 3 values
                    .registerTypeAdapter(Coords.class, (JsonDeserializer<Coords>) (json, typeOfT, context) -> {
                        if (!json.isJsonArray()) {
                            throw new JsonParseException("Expected array for Coords, got: " + json);
                        }
                        JsonArray arr = json.getAsJsonArray();
                        Coords c = new Coords();
                        c.x = arr.get(0).getAsInt();
                        c.y = arr.get(1).getAsInt();
                        c.z = arr.get(2).getAsInt();
                        return c;
                    })
                    .registerTypeAdapter(DroppedBy.class, (JsonDeserializer<DroppedBy>) (json, typeOfT, context) -> {
                        DroppedBy db = new DroppedBy();
                        JsonObject obj = json.getAsJsonObject();

                        db.name = obj.has("name") ? obj.get("name").getAsString() : null;
                        db.coords = new ArrayList<>();

                        if (obj.has("coords")) {
                            JsonElement coordsElem = obj.get("coords");

                            if (coordsElem.isJsonNull() || (coordsElem.isJsonPrimitive() && coordsElem.getAsJsonPrimitive().isBoolean())) {
                                // leave coords empty
                            } else if (coordsElem.isJsonArray()) {
                                JsonArray arr = coordsElem.getAsJsonArray();

                                // detect ARRAY<NUMBER> → single Coords
                                boolean allNumbers = arr.size() == 3;
                                for (int i = 0; i < arr.size() && allNumbers; i++) {
                                    JsonElement e = arr.get(i);
                                    if (!e.isJsonPrimitive() || !e.getAsJsonPrimitive().isNumber()) {
                                        allNumbers = false;
                                    }
                                }

                                if (allNumbers) {
                                    db.coords.add(context.deserialize(arr, Coords.class));
                                } else {
                                    // treat as ARRAY<ARRAY<NUMBER>>
                                    for (JsonElement e : arr) {
                                        if (e.isJsonArray()) {
                                            db.coords.add(context.deserialize(e, Coords.class));
                                        }
                                    }
                                }
                            }
                        }
                        return db;
                    })

                    //subtypes
                    .registerTypeAdapter(WeaponType.class, (JsonDeserializer<WeaponType>)
                            (json, typeOfT, ctx) -> EnumUtils.safeValueOf(WeaponType.class, json.getAsString()))
                    .registerTypeAdapter(IngredientType.class, (JsonDeserializer<IngredientType>)
                            (json, typeOfT, ctx) -> EnumUtils.safeValueOf(IngredientType.class, json.getAsString()))
                    .registerTypeAdapter(MaterialType.class, (JsonDeserializer<MaterialType>)
                            (json, typeOfT, ctx) -> EnumUtils.safeValueOf(MaterialType.class, json.getAsString()))
                    .registerTypeAdapter(CharmType.class, (JsonDeserializer<CharmType>)
                            (json, typeOfT, ctx) -> EnumUtils.safeValueOf(CharmType.class, json.getAsString()))
                    .registerTypeAdapter(TomeType.class, (JsonDeserializer<TomeType>)
                            (json, typeOfT, ctx) -> EnumUtils.safeValueOf(TomeType.class, json.getAsString()))
                    .registerTypeAdapter(AccessoryType.class, (JsonDeserializer<AccessoryType>)
                            (json, typeOfT, ctx) -> EnumUtils.safeValueOf(AccessoryType.class, json.getAsString()))
                    .registerTypeAdapter(ToolType.class, (JsonDeserializer<ToolType>)
                            (json, typeOfT, ctx) -> EnumUtils.safeValueOf(ToolType.class, json.getAsString()))
                    .registerTypeAdapter(ArmourType.class, (JsonDeserializer<ArmourType>)
                            (json, typeOfT, ctx) -> EnumUtils.safeValueOf(ArmourType.class, json.getAsString()))

                    .registerTypeAdapter(MajorId.class, (JsonDeserializer<MajorId>)
                            (json, typeOfT, ctx) -> EnumUtils.safeValueOf(MajorId.class, json.getAsString()))
                    .registerTypeAdapter(CraftableType.class, (JsonDeserializer<CraftableType>)
                            (json, typeOfT, ctx) -> EnumUtils.safeValueOf(CraftableType.class, json.getAsString()))
                    .registerTypeAdapter(DropRestriction.class, (JsonDeserializer<DropRestriction>)
                            (json, typeOfT, ctx) -> EnumUtils.safeValueOf(DropRestriction.class, json.getAsString()))
                    .registerTypeAdapter(CraftingStation.class, (JsonDeserializer<CraftingStation>)
                            (json, typeOfT, ctx) -> EnumUtils.safeValueOf(CraftingStation.class, json.getAsString()))
                    .registerTypeAdapter(DropMetaEvent.class, (JsonDeserializer<DropMetaEvent>)
                            (json, typeOfT, ctx) -> EnumUtils.safeValueOf(DropMetaEvent.class, json.getAsString()))
                    .registerTypeAdapter(DropMetaName.class, (JsonDeserializer<DropMetaName>)
                            (json, typeOfT, ctx) -> EnumUtils.safeValueOf(DropMetaName.class, json.getAsString()))
                    .registerTypeAdapter(DropMetaType.class, (JsonDeserializer<DropMetaType>)
                            (json, typeOfT, ctx) -> EnumUtils.safeValueOf(DropMetaType.class, json.getAsString()))
                    .registerTypeAdapter(ClassList.class, (JsonDeserializer<ClassList>)
                            (json, typeOfT, ctx) -> EnumUtils.safeValueOf(ClassList.class, json.getAsString()))
                    .registerTypeAdapter(ArmourMaterial.class, (JsonDeserializer<ArmourMaterial>)
                            (json, typeOfT, ctx) -> EnumUtils.safeValueOf(ArmourMaterial.class, json.getAsString()))
                    .registerTypeAdapter(Restriction.class, (JsonDeserializer<Restriction>)
                            (json, typeOfT, ctx) -> EnumUtils.safeValueOf(Restriction.class, json.getAsString()))
                    .registerTypeAdapter(Quest.class, (JsonDeserializer<Quest>)
                            (json, typeOfT, ctx) -> EnumUtils.safeValueOf(Quest.class, json.getAsString()))
                    // dropMetaType becomes changes strings to a set with one item and arrays to a set with multiple items
                    .registerTypeAdapter(new TypeToken<Set<DropMetaType>>() {}.getType(),
                            (JsonDeserializer<Set<DropMetaType>>) (json, typeOfT, context) -> {
                                Set<DropMetaType> result = new HashSet<>();

                                if (json.isJsonArray()) {
                                    for (JsonElement element : json.getAsJsonArray()) {
                                        result.add(context.deserialize(element, DropMetaType.class));
                                    }
                                } else {
                                    // Single string → wrap into Set
                                    result.add(context.deserialize(json, DropMetaType.class));
                                }

                                return result;
                            }
                    )
                    .create();

            // create a new gson with a custom deserializer and the custom type adapters
            Gson gson = new GsonBuilder().registerTypeAdapter(WynnItem.class, new ItemDeserializer(customGson)).create();
            Type type = new TypeToken<Map<String, WynnItem>>() {}.getType();
            return gson.fromJson(response.body(), type);

        } catch (IOException | InterruptedException e) {
            e.printStackTrace();
            return null;
        }
    }

    public static void printReport() {
        System.out.println("=== Unknown Fields Report ===");
        for (String path : itemDataBaseUnknownFieldsTracker.unknownFields.keySet()) {
            Set<String> types = itemDataBaseUnknownFieldsTracker.unknownFields.get(path);
            Set<Object> values = itemDataBaseUnknownFieldsTracker.unknownFieldsValues.getOrDefault(path, Set.of());

            System.err.println("Field: " + path);
            System.err.println("  Types: " + types);

            if (values.size() < 100) {
                System.err.println("  Values: " + values);
            } else {
                System.err.println("  Values: more than 100 unique values (" + values.size() + " total)");
            }

            System.err.println();
        }


        System.out.println("=== Unknown Enum Values ===");
        if (unknownEnumValues.isEmpty()) {
            System.out.println("  (none)");
        } else {
            for (String enumValue : unknownEnumValues) {
                System.err.println("  " + enumValue);
            }
        }
    }


    public static WynnItem searchItem(String name) {
        try {
            HttpClient client = HttpClient.newHttpClient();
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create("https://api.wynncraft.com/v3/item/search/" + name))
                    .GET()
                    .build();
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            int status = response.statusCode();
            if (status != 200) {
                System.out.println("api had response " + status);
                return null;
            }

            String body = response.body().trim();
            if (!(body.startsWith("{") || body.startsWith("["))) {
                return null;
            }

            Gson gson = new GsonBuilder().setPrettyPrinting().create();
            JsonElement jsonElement = JsonParser.parseString(body);
            System.out.println(gson.toJson(jsonElement));
            return null;

        } catch (IOException | InterruptedException e) {
            e.printStackTrace();
            return null;
        }
    }

    public static void getItemMeta() {
        try {
            HttpClient client = HttpClient.newHttpClient();
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create("https://api.wynncraft.com/v3/item/metadata"))
                    .GET()
                    .build();
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            int status = response.statusCode();
            if (status != 200) {
                System.out.println("api had response " + status);
                return;
            }

            String body = response.body().trim();
            if (!(body.startsWith("{") || body.startsWith("["))) {
                return;
            }

            Gson gson = new GsonBuilder().setPrettyPrinting().create();
            JsonElement jsonElement = JsonParser.parseString(body);
            System.out.println(gson.toJson(jsonElement));

        } catch (IOException | InterruptedException e) {
            e.printStackTrace();
        }
    }
}
