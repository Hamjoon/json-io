package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;

public class JsonObject_isCollection_4_SBTest {

    @Test
    public void testIsCollection() throws Exception {
        // 1. target is a Collection -> true
        JsonObject joCollection = new JsonObject();
        setPrivateField(joCollection, "target", new ArrayList<>());
        assertTrue("When target is a Collection, isCollection() should return true", joCollection.isCollection());

        // 2. containsKey("items") without "keys" and javaType is non‑array -> true
        JsonObject joItemsNonArray = new JsonObject();
        joItemsNonArray.put("items", Collections.emptyList()); // simulate presence of ITEMS
        setPrivateField(joItemsNonArray, "javaType", String.class);
        assertTrue("When ITEMS present, KEYS absent and javaType is non‑array, isCollection() should return true",
                joItemsNonArray.isCollection());

        // 3. containsKey("items") without "keys" but javaType is null -> false
        JsonObject joItemsNoType = new JsonObject();
        joItemsNoType.put("items", Collections.emptyList());
        setPrivateField(joItemsNoType, "javaType", null);
        assertFalse("When javaType is null, isCollection() should return false", joItemsNoType.isCollection());

        // 4. containsKey("items") without "keys" but javaType is an array -> false
        JsonObject joItemsArrayType = new JsonObject();
        joItemsArrayType.put("items", Collections.emptyList());
        setPrivateField(joItemsArrayType, "javaType", String[].class);
        assertFalse("When javaType is an array, isCollection() should return false", joItemsArrayType.isCollection());

        // 5. No special keys and target not a collection -> false
        JsonObject joDefault = new JsonObject();
        setPrivateField(joDefault, "target", new HashMap<>()); // not a Collection
        assertFalse("Default case should return false", joDefault.isCollection());
    }

    /**
     * Utility to set a private field via reflection.
     */
    private static void setPrivateField(Object instance, String fieldName, Object value) throws Exception {
        Field f = instance.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        f.set(instance, value);
    }
}
