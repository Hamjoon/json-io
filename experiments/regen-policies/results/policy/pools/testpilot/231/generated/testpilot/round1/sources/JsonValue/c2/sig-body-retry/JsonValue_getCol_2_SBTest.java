package com.cedarsoftware.io;

import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class JsonValue_getCol_2_SBTest {

    @Test
    public void testGetCol() throws Exception {
        // Use Unsafe to create an instance of JsonValue without invoking any constructor.
        // This works even if JsonValue is abstract, an inner class, or has only private constructors.
        sun.misc.Unsafe unsafe = getUnsafe();

        JsonValue jsonValue = (JsonValue) unsafe.allocateInstance(JsonValue.class);

        // Directly set the private 'col' field to the value we want to test.
        Field colField = JsonValue.class.getDeclaredField("col");
        colField.setAccessible(true);
        colField.setInt(jsonValue, 42);

        // Verify that getCol() returns the column we set (42)
        assertEquals(42, jsonValue.getCol());
    }

    /**
     * Retrieves the {@code sun.misc.Unsafe} instance via reflection.
     *
     * @return the Unsafe instance
     * @throws Exception if the Unsafe instance cannot be obtained
     */
    private static sun.misc.Unsafe getUnsafe() throws Exception {
        Field f = sun.misc.Unsafe.class.getDeclaredField("theUnsafe");
        f.setAccessible(true);
        return (sun.misc.Unsafe) f.get(null);
    }
}
