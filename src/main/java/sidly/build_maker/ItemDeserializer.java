package sidly.build_maker;

import com.google.gson.*;

import java.lang.reflect.Field;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.*;

import sidly.build_maker.enums.*;
import sidly.build_maker.enums.sub_types.*;
import sidly.build_maker.ItemApiResponse.Item.*;

public class ItemDeserializer implements JsonDeserializer<ItemApiResponse.Item> {
    private final Gson delegate;

    public ItemDeserializer(Gson delegate) {
        this.delegate = delegate;
    }

    @Override
    public ItemApiResponse.Item deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context) throws JsonParseException {
        if (!json.isJsonObject()) {
            System.err.println("Expected JSON object for Item, got: " + json);
            return new ItemApiResponse.Item(); // fallback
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
                    Craftable.class,
                    DropRestriction.class,
                    CraftingType.class
            );

            // after deserializing
            ItemApiResponse.Item item = delegate.fromJson(obj, ItemApiResponse.Item.class);
            ApiUtils.itemDataBaseUnknownFieldsTracker.detectUnknownFields(obj, ItemApiResponse.Item.class, "root", customAdapters);
            return item;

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
