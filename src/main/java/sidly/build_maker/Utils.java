package sidly.build_maker;

import sidly.build_maker.enums.Identification;
import sidly.build_maker.enums.ItemType;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class Utils {
    public static List<String> getById(Identification identification, ItemType type) {
        return Main.itemDatabase.entrySet().stream()
                .filter(entry -> entry.getValue().type == type)
                // Sort entries by the desired value
                .sorted(Comparator.comparingDouble(
                        entry -> entry.getValue().getIdentification(identification).getIdPercent(100)
                ))
                // Map to keys only
                .map(Map.Entry::getKey)
                .toList();
    }
}
