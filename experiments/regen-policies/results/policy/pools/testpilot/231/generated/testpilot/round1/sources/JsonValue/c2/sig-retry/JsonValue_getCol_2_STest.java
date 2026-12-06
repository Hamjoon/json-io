package com.cedarsoftware.io;

import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

/**
 * Tests the {@link JsonValue#getCol()} method.
 */
public class JsonValue_getCol_2_STest {

    @Test
    public void testGetCol() throws Exception {
        // --------------------------------------------------------------------
        // 1. Obtain an instance of JsonValue without invoking any constructor.
        //    JsonValue is abstract, so we use Unsafe.allocateInstance which
        //    creates an object without calling a constructor.
        // --------------------------------------------------------------------
        // Obtain the Unsafe instance
        Field unsafeField = sun.misc.Unsafe.class.getDeclaredField("theUnsafe");
        unsafeField.setAccessible(true);
        sun.misc.Unsafe unsafe = (sun.misc.Unsafe) unsafeField.get(null);

        // Allocate a JsonValue instance
        JsonValue jsonValue = (JsonValue) unsafe.allocateInstance(JsonValue.class);

        // --------------------------------------------------------------------
        // 2. Force‑set the private column field to a known value.
        //    The field is called "col" in the library source; if it is named
        //    differently we fall back to "column".
        // --------------------------------------------------------------------
        Field colField;
        try {
            colField = JsonValue.class.getDeclaredField("col");
        } catch (NoSuchFieldException e) {
            colField = JsonValue.class.getDeclaredField("column");
        }
        colField.setAccessible(true);
        int expectedCol = 123;
        colField.setInt(jsonValue, expectedCol);

        // --------------------------------------------------------------------
        // 3. Verify that getCol() returns the value we injected.
        // --------------------------------------------------------------------
        assertEquals("JsonValue#getCol() should return the column that was set",
                     expectedCol, jsonValue.getCol());
    }
}
