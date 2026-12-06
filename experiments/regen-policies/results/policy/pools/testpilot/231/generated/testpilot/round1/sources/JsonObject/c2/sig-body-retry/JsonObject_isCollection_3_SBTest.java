package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.*;

public class JsonObject_isCollection_3_SBTest {

    @Test
    public void testIsCollection() throws Exception {
        // 1. target is a Collection -> should be true
        JsonObject joCollection = new JsonObject();
        setPrivateField(joCollection, "target", new ArrayList<>());
        assertTrue("When target is a Collection, isCollection() must return true", joCollection.isCollection());

        // 2. target is a Map -> should be false
        JsonObject joMap = new JsonObject();
        setPrivateField(joMap, "target", new HashMap<>());
        assertFalse("When target is a Map, isCollection() must return false", joMap.isCollection());

        // 3. items != null, keys == null, raw type is non‑array -> should be true
        JsonObject joItemsNonArray = new JsonObject() {
            @Override
            public Class<?> getRawType() {
                return String.class; // non‑array type
            }
        };
        setPrivateField(joItemsNonArray, "target", null);
        setPrivateField(joItemsNonArray, "items", Arrays.asList(1, 2, 3));
        setPrivateField(joItemsNonArray, "keys", null);
        assertTrue("When items are present, keys are null and raw type is not an array, isCollection() must return true",
                joItemsNonArray.isCollection());

        // 4. items != null, keys == null, raw type is an array -> should be false
        JsonObject joItemsArray = new JsonObject() {
            @Override
            public Class<?> getRawType() {
                return int[].class; // array type
            }
        };
        setPrivateField(joItemsArray, "target", null);
        setPrivateField(joItemsArray, "items", Arrays.asList(1, 2, 3));
        setPrivateField(joItemsArray, "keys", null);
        assertFalse("When items are present, keys are null but raw type is an array, isCollection() must return false",
                joItemsArray.isCollection());

        // 5. none of the above conditions met -> should be false
        JsonObject joDefault = new JsonObject();
        setPrivateField(joDefault, "target", null);
        setPrivateField(joDefault, "items", null);
        setPrivateField(joDefault, "keys", null);
        assertFalse("When no conditions for collection are met, isCollection() must return false", joDefault.isCollection());
    }

    /**
     * Utility method to set a private field via reflection.
     * Works even when the instance is an anonymous subclass of {@link JsonObject}
     * by walking up the class hierarchy until the field is found.
     */
    private static void setPrivateField(Object instance, String fieldName, Object value) throws Exception {
        Class<?> cls = instance.getClass();
        while (cls != null) {
            try {
                Field f = cls.getDeclaredField(fieldName);
                f.setAccessible(true);
                f.set(instance, value);
                return;
            } catch (NoSuchFieldException ignored) {
                // Continue searching in the superclass
                cls = cls.getSuperclass();
            }
        }
        throw new NoSuchFieldException("Field '" + fieldName + "' not found in class hierarchy of " + instance.getClass());
    }
}
