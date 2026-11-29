package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class JsonObject_isCollection_3_SBTest {

    @Test
    public void testIsCollection() throws Exception {
        // 1. target is a Collection -> should be true
        JsonObject collObj = new JsonObject(new ArrayList<>());
        assertTrue("Collection target should be reported as a collection", collObj.isCollection());

        // 2. target is a Map -> should be false (maps are not collections)
        JsonObject mapObj = new JsonObject(new HashMap<>());
        assertFalse("Map target should not be reported as a collection", mapObj.isCollection());

        // Helper to inject private fields
        java.lang.reflect.Field itemsField = JsonObject.class.getDeclaredField("items");
        itemsField.setAccessible(true);
        java.lang.reflect.Field keysField = JsonObject.class.getDeclaredField("keys");
        keysField.setAccessible(true);

        // 3. items != null, keys == null, raw type is non‑array -> should be true
        JsonObject itemsObj = new JsonObject(new Object()) {
            @Override
            protected Class<?> getRawType() {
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
        JsonObject arrayTypeObj = new JsonObject(new Object()) {
            @Override
            protected Class<?> getRawType() {
                return int[].class; // array type
            }
        };
        itemsField.set(arrayTypeObj, dummyItems);
        keysField.set(arrayTypeObj, null);
        assertFalse("When items exist but raw type is an array, should not be a collection",
                arrayTypeObj.isCollection());
    }
}
