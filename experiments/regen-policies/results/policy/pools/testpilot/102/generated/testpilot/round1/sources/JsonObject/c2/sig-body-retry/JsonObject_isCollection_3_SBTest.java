package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class JsonObject_isCollection_3_SBTest {

    @Test
    public void testIsCollection() throws Exception {
        // Access private fields of JsonObject via reflection
        java.lang.reflect.Field targetField = JsonObject.class.getDeclaredField("target");
        targetField.setAccessible(true);
        java.lang.reflect.Field itemsField = JsonObject.class.getDeclaredField("items");
        itemsField.setAccessible(true);
        java.lang.reflect.Field keysField = JsonObject.class.getDeclaredField("keys");
        keysField.setAccessible(true);

        // 1. target is a Collection -> should be true
        JsonObject collObj = new JsonObject();
        targetField.set(collObj, new ArrayList<>());
        assertTrue("Collection target should be reported as a collection", collObj.isCollection());

        // 2. target is a Map -> should be false (maps are not collections)
        JsonObject mapObj = new JsonObject();
        targetField.set(mapObj, new HashMap<>());
        assertFalse("Map target should not be reported as a collection", mapObj.isCollection());

        // 3. items != null, keys == null, raw type is non‑array -> should be true
        JsonObject itemsObj = new JsonObject() {
            @Override
            public Class<?> getRawType() {
                return String.class; // non‑array type
            }
        };
        List<Object> dummyItems = new ArrayList<>();
        dummyItems.add("dummy");
        itemsField.set(itemsObj, dummyItems);
        keysField.set(itemsObj, null); // ensure keys is null
        assertTrue("When items exist and raw type is not an array, should be a collection",
                itemsObj.isCollection());

        // 4. items != null, keys == null, raw type is an array -> should be false
        JsonObject arrayTypeObj = new JsonObject() {
            @Override
            public Class<?> getRawType() {
                return int[].class; // array type
            }
        };
        itemsField.set(arrayTypeObj, dummyItems);
        keysField.set(arrayTypeObj, null);
        assertFalse("When items exist but raw type is an array, should not be a collection",
                arrayTypeObj.isCollection());
    }
}
