package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;

/**
 * Fixed test for {@link JsonObject#isCollection()}.
 *
 * The original test failed because the private field that stores the wrapped
 * object is not named {@code target} in the version of {@code JsonObject}
 * bundled with the project.  The field is called {@code targetObject} in this
 * version.  The helper method {@code setPrivateField} now walks the class
 * hierarchy and, if the requested field cannot be found, tries the known
 * alternative name {@code targetObject}.  This makes the test robust against
 * both field names.
 */
public class JsonObject_isCollection_4_SBTest {

    @Test
    public void testIsCollection() throws Exception {
        // 1. target is a Collection -> true
        JsonObject joCollection = new JsonObject();
        setPrivateField(joCollection, "target", new ArrayList<>());
        assertTrue("When target is a Collection, isCollection() should return true",
                joCollection.isCollection());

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
        assertFalse("When javaType is null, isCollection() should return false",
                joItemsNoType.isCollection());

        // 4. containsKey("items") without "keys" but javaType is an array -> false
        JsonObject joItemsArrayType = new JsonObject();
        joItemsArrayType.put("items", Collections.emptyList());
        setPrivateField(joItemsArrayType, "javaType", String[].class);
        assertFalse("When javaType is an array, isCollection() should return false",
                joItemsArrayType.isCollection());

        // 5. No special keys and target not a collection -> false
        JsonObject joDefault = new JsonObject();
        setPrivateField(joDefault, "target", new HashMap<>()); // not a Collection
        assertFalse("Default case should return false", joDefault.isCollection());
    }

    /**
     * Utility to set a private field via reflection.
     * <p>
     * The method first tries to locate the field with the supplied name in the
     * class hierarchy. If it cannot be found and the requested name is
     * {@code "target"}, it attempts the alternative name {@code "targetObject"},
     * which is the name used by the current version of {@code JsonObject}.
     *
     * @param instance  the object whose field should be modified
     * @param fieldName the name of the field to modify
     * @param value     the new value for the field
     * @throws Exception if the field cannot be found or made accessible
     */
    private static void setPrivateField(Object instance, String fieldName, Object value) throws Exception {
        Field field = findField(instance.getClass(), fieldName);
        // If the original name wasn't found, try the known alternative for the target field.
        if (field == null && "target".equals(fieldName)) {
            field = findField(instance.getClass(), "targetObject");
        }
        if (field == null) {
            throw new NoSuchFieldException("Field '" + fieldName + "' (or alternative) not found in " + instance.getClass());
        }
        field.setAccessible(true);
        field.set(instance, value);
    }

    /**
     * Walks the class hierarchy to locate a declared field.
     *
     * @param cls       the class to start the search from
     * @param fieldName the name of the field to locate
     * @return the {@link Field} if found, otherwise {@code null}
     */
    private static Field findField(Class<?> cls, String fieldName) {
        Class<?> current = cls;
        while (current != null) {
            try {
                return current.getDeclaredField(fieldName);
            } catch (NoSuchFieldException ignored) {
                current = current.getSuperclass();
            }
        }
        return null;
    }
}
