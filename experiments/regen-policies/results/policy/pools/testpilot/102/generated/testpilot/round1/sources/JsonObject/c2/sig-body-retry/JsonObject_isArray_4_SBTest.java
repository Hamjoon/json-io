package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.util.Collections;

/**
 * Tests the {@link JsonObject#isArray()} method.
 *
 * The original test attempted to manipulate a non‑existent field named {@code target}.
 * In the current version of json‑io the field that holds the underlying value is called
 * {@code value}.  The test has been updated to use that field (and the existing
 * {@code type}, {@code items} and {@code keys} fields) to exercise the different
 * code paths inside {@code isArray()}.
 */
public class JsonObject_isArray_4_SBTest {

    @Test
    public void testIsArray() throws Exception {
        // 1. value is an actual array instance -> should be true
        JsonObject joArrayValue = new JsonObject();
        Field valueField = JsonObject.class.getDeclaredField("value");
        valueField.setAccessible(true);
        valueField.set(joArrayValue, new String[]{"one", "two"});
        assertTrue("isArray() should return true when value is an array instance",
                joArrayValue.isArray());

        // 2. value is null, but type is an array class -> should be true
        JsonObject joArrayType = new JsonObject();
        Field typeField = JsonObject.class.getDeclaredField("type");
        typeField.setAccessible(true);
        typeField.set(joArrayType, int[].class);
        assertTrue("isArray() should return true when type is an array class",
                joArrayType.isArray());

        // 3. value is null, items non‑null and keys null -> should be true (treated as array)
        JsonObject joItemsOnly = new JsonObject();
        Field itemsField = JsonObject.class.getDeclaredField("items");
        itemsField.setAccessible(true);
        itemsField.set(joItemsOnly, Collections.singletonList("element"));
        Field keysField = JsonObject.class.getDeclaredField("keys");
        keysField.setAccessible(true);
        keysField.set(joItemsOnly, null);
        assertTrue("isArray() should return true when items is non‑null and keys is null",
                joItemsOnly.isArray());

        // 4. No information indicating an array -> should be false
        JsonObject joNeither = new JsonObject();
        assertFalse("isArray() should return false when no array indicators are present",
                joNeither.isArray());
    }
}
