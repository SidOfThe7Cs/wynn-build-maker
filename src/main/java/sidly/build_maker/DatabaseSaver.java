package sidly.build_maker;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.lang.reflect.Type;
import java.util.HashSet;
import java.util.Set;

public class DatabaseSaver {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Type SET_TYPE = new TypeToken<Set<String>>(){}.getType();

    /**
     * Saves a Set<String> to a JSON file.
     */
    public static void saveSet(File file, Set<String> set) {
        try (FileWriter writer = new FileWriter(file)) {
            GSON.toJson(set, SET_TYPE, writer);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Loads a Set<String> from a JSON file.
     * Returns an empty set if the file doesn't exist or is invalid.
     */
    public static Set<String> loadSet(File file) {
        if (!file.exists()) {
            return new HashSet<>();
        }
        try (FileReader reader = new FileReader(file)) {
            Set<String> loaded = GSON.fromJson(reader, SET_TYPE);
            return loaded != null ? loaded : new HashSet<>();
        } catch (Exception e) {
            e.printStackTrace();
            return new HashSet<>();
        }
    }

    /**
     * Prints differences between two sets.
     * - Strings present in newSet but not in oldSet
     * - Strings present in oldSet but not in newSet
     */
    public static void printDifferences(Set<String> oldSet, Set<String> newSet) {
        Set<String> added = new HashSet<>(newSet);
        added.removeAll(oldSet);

        Set<String> removed = new HashSet<>(oldSet);
        removed.removeAll(newSet);

        if (added.isEmpty() && removed.isEmpty()) {
            System.out.println("No differences.");
            return;
        }

        if (!added.isEmpty()) {
            System.out.println("Added:");
            added.forEach(s -> System.out.println("  + " + s));
        }

        if (!removed.isEmpty()) {
            System.out.println("Removed:");
            removed.forEach(s -> System.out.println("  - " + s));
        }
    }
}
