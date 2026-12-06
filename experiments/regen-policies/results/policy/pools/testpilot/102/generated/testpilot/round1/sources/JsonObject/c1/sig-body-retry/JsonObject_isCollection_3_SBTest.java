package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;
import java.lang.reflect.*;
import java.util.function.BiConsumer;

public class JsonObject_isCollection_3_SBTest {

    @Test
    public void testIsCollection() throws Exception {
        // Helper to set private fields via reflection
        BiConsumer<Object, Object> setTarget = (obj, value) -> {
            try {
                Field f = JsonObject.class.getDeclaredField("target");
                f.setAccessible(true);
                f.set(obj, value);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        };
        BiConsumer<Object, Object> setItems = (obj, value) -> {
            try {
                Field f = JsonObject.class.getDeclaredField("items");
                f.setAccessible(true);
                f.set(obj, value);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        };
        BiConsumer<Object, Object> setKeys = (obj, value) -> {
            try {
                Field f = JsonObject.class.getDeclaredField("keys");
                f.setAccessible(true);
                f.set(obj, value);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        };

        // 1. target is a Collection -> true
        JsonObject jo1 = new JsonObject() {
            @Override
            public Class<?> getRawType() { return null; }
        };
        setTarget.accept(jo1, new ArrayList<>());
        setItems.accept(jo1, null);
        setKeys.accept(jo1, null);
        assertTrue("Collection target should be reported as collection", jo1.isCollection());

        // 2. target is a Map -> false
        JsonObject jo2 = new JsonObject() {
            @Override
            public Class<?> getRawType() { return null; }
        };
        setTarget.accept(jo2, new HashMap<>());
        setItems.accept(jo2, null);
        setKeys.accept(jo2, null);
        assertFalse("Map target should not be reported as collection", jo2.isCollection());

        // 3. non‑collection, non‑map, items present, keys null, raw type not array -> true
        JsonObject jo3 = new JsonObject() {
            @Override
            public Class<?> getRawType() { return String.class; } // non‑array type
        };
        setTarget.accept(jo3, null);
        setItems.accept(jo3, new Object[]{ "value" });
        setKeys.accept(jo3, null);
        assertTrue("Items with non‑array raw type should be reported as collection", jo3.isCollection());

        // 4. same as above but raw type is an array -> false
        JsonObject jo4 = new JsonObject() {
            @Override
            public Class<?> getRawType() { return int[].class; } // array type
        };
        setTarget.accept(jo4, null);
        setItems.accept(jo4, new Object[]{ 42 });
        setKeys.accept(jo4, null);
        assertFalse("Items with array raw type should not be reported as collection", jo4.isCollection());
    }
}
