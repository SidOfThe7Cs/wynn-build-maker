package sidly.build_maker;

import com.google.gson.*;

import java.lang.reflect.Type;
import java.util.*;

import sidly.build_maker.enums.*;
import sidly.build_maker.enums.sub_types.*;
import sidly.build_maker.WynnItem.*;

public class ItemDeserializer implements JsonDeserializer<WynnItem> {
    private final Gson delegate;

    public ItemDeserializer(Gson delegate) {
        this.delegate = delegate;
    }

    @Override
    public WynnItem deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context) throws JsonParseException {
        if (!json.isJsonObject()) {
            System.err.println("Expected JSON object for Item, got: " + json);
            return new WynnItem(); // fallback
        }
        JsonObject obj = json.getAsJsonObject();

        try {

            // collect all classes that have custom adapters
            Set<Class<?>> customAdapters = Set.of(
                    Icon.class,
                    Icon.Value.CustomModelData.class,
                    IdentificationData.class,
                    AttackSpeed.class,
                    WeaponType.class,
                    IngredientType.class,
                    MaterialType.class,
                    CharmType.class,
                    TomeType.class,
                    AccessoryType.class,
                    ToolType.class,
                    ArmourType.class,
                    Rarity.class,
                    Identification.class,
                    MajorId.class,
                    CraftableType.class,
                    DropRestriction.class,
                    CraftingStation.class
            );

            // after deserializing
            WynnItem wynnItem = delegate.fromJson(obj, WynnItem.class);
            ApiUtils.itemDataBaseUnknownFieldsTracker.detectUnknownFields(obj, WynnItem.class, "root", customAdapters);
            return wynnItem;

        } catch (JsonSyntaxException e) {
            System.err.println("Failed to parse JSON: " + e.getMessage());
            Gson gsonPretty = new GsonBuilder().setPrettyPrinting().create();
            String prettyJson = gsonPretty.toJson(obj);
            System.err.println("Offending JSON snippet:\n" + prettyJson);

            throw e;
        }
    }

    private boolean isPrimitiveOrWrapper(Class<?> type) {
        return type.isPrimitive() ||
                type == String.class ||
                Number.class.isAssignableFrom(type) ||
                type == Boolean.class ||
                type == Character.class;
    }

}
