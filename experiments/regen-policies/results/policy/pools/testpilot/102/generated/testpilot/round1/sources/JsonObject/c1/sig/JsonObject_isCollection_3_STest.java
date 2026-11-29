package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;

public class JsonObject_isCollection_3_STest {

    @Test
    public void testIsCollection() throws Exception {
        // Create a JsonObject using the no‑arg constructor (used by the library during deserialization)
        JsonObject jsonObject = new JsonObject();

        // ---- Positive case: underlying value is a Collection ----
        List<String> list = new ArrayList<>();
        list.add("one");
        list.add("two");

        // Inject the list into the private 'value' field of JsonObject
        Field valueField = JsonObject.class.getDeclaredField("value");
        valueField.setAccessible(true);
        valueField.set(jsonObject, list);

        // The method should recognise the injected List as a collection
        assertTrue("JsonObject should report true when its value is a Collection", jsonObject.isCollection());

        // ---- Negative case 1: underlying value is a Map (not a Collection) ----
        Map<String, Integer> map = new HashMap<>();
        map.put("a", 1);
        valueField.set(jsonObject, map);
        assertFalse("JsonObject should report false when its value is a Map", jsonObject.isCollection());

        // ---- Negative case 2: underlying value is a plain Object (e.g., String) ----
        valueField.set(jsonObject, "just a string");
        assertFalse("JsonObject should report false when its value is a non‑collection object", jsonObject.isCollection());

        // ---- Negative case 3: underlying value is null ----
        valueField.set(jsonObject, null);
        assertFalse("JsonObject should report false when its value is null", jsonObject.isCollection());
    }
}
