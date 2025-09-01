package sidly.build_maker;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import sidly.build_maker.enums.ItemType;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class Main {
    public static void main(String[] args) {
        Map<String, ItemApiResponse.Item> itemDatabase = ApiUtils.getItemDatabase();
        ApiUtils.itemDataBaseUnknownFieldsTracker.printReport();
        for (String unknownValue : ApiUtils.unknownEnumValues) {
            System.err.println(unknownValue);
        }


        //Set<Object> info = getAllOptions(itemDatabase, item -> item);
        //System.out.println("info: " + info);

        //ItemApiResponse.Item item = itemDatabase.get("Cosmic Visor");
        //System.out.println(item.internalName + " " + item.requirements.quest);


        //Gson gson = new GsonBuilder().setPrettyPrinting().create();
        //string json = gson.toJson(item);
        //System.out.println(json);

        //ApiUtils.searchItem("waist");

    }

    @SuppressWarnings("unchecked")
    public static <T> Set<T> getAllOptions(
            Map<String, ItemApiResponse.Item> items,
            java.util.function.Function<ItemApiResponse.Item, ?> mapper) {

        return items.values().stream()
                .map(mapper)
                .filter(Objects::nonNull)
                .flatMap(value -> {
                    if (value instanceof Collection<?> col) {
                        return ((Collection<T>) col).stream();
                    } else {
                        return Stream.of((T) value);
                    }
                })
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
    }


    public static Set<String> searchDB(Map<String, ItemApiResponse.Item> itemDatabase, String query) {
        Set<String> options = new HashSet<>();
        for (String entry : itemDatabase.keySet()) {
            if (entry.contains(query)) options.add(entry);
        }
        return options;
    }

}

/*
TODO

 */