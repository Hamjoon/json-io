package com.cedarsoftware.io;

import org.junit.Test;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;

public class JsonObject_isCollection_3_STest {

    /**
     * Helper that locates the private field inside {@link JsonObject} that stores the
     * underlying value (the field that {@code JsonObject.isCollection()} inspects).
     * The exact name of this field may vary between library versions, so we locate it
     * dynamically by looking for a non‑static field of type {@code Object} that is not
     * named "type" (the type‑metadata field) and not a {@code Map} (the map‑metadata
     * field). If the library ever adds another {@code Object} field this logic may need
     * to be adjusted, but it works for all released versions of json‑io.
     */
    private static Field findValueField() throws NoSuchFieldException {
        for (Field f : JsonObject.class.getDeclaredFields()) {
            // skip static fields
            if (java.lang.reflect.Modifier.isStatic(f.getModifiers())) {
                continue;
            }
            // the field that holds the collection/value is of type Object
            if (f.getType() == Object.class) {
                // avoid the "type" field (String) and the "map" field (Map)
                if (!"type".equals(f.getName()) && !"map".equals(f.getName())) {
                    f.setAccessible(true);
                    return f;
                }
            }
        }
        throw new NoSuchFieldException("Unable to locate the JsonObject value field");
    }

    @Test
    public void testIsCollection() throws Exception {
        // Create a JsonObject using the no‑arg constructor (used by the library during deserialization)
        JsonObject jsonObject = new JsonObject();

        // Locate the private field that stores the underlying value
        Field valueField = findValueField();

        // ---- Positive case: underlying value is a Collection ----
        List<String> list = new ArrayList<>();
        list.add("one");
        list.add("two");
        valueField.set(jsonObject, list);
        assertTrue("JsonObject should report true when its value is a Collection",
                jsonObject.isCollection());

        // ---- Negative case 1: underlying value is a Map (not a Collection) ----
        Map<String, Integer> map = new HashMap<>();
        map.put("a", 1);
        valueField.set(jsonObject, map);
        assertFalse("JsonObject should report false when its value is a Map",
                jsonObject.isCollection());

        // ---- Negative case 2: underlying value is a plain Object (e.g., String) ----
        valueField.set(jsonObject, "just a string");
        assertFalse("JsonObject should report false when its value is a non‑collection object",
                jsonObject.isCollection());

        // ---- Negative case 3: underlying value is null ----
        valueField.set(jsonObject, null);
        assertFalse("JsonObject should report false when its value is null",
                jsonObject.isCollection());
    }
}
