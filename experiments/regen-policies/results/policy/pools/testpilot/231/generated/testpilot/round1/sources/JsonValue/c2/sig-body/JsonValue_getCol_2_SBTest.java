package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonValue_getCol_2_SBTest {

    @Test
    public void testGetCol() throws Exception {
        JsonValue jsonValue;

        // Try the most common constructor (line, col, type, value)
        try {
            java.lang.reflect.Constructor<JsonValue> ctor =
                    JsonValue.class.getDeclaredConstructor(int.class, int.class, char.class, String.class);
            ctor.setAccessible(true);
            jsonValue = ctor.newInstance(1, 42, 's', "sample");
        } catch (NoSuchMethodException e) {
            // Fallback: use a no‑arg constructor (if it exists) and set the private field directly
            java.lang.reflect.Constructor<JsonValue> noArgCtor = JsonValue.class.getDeclaredConstructor();
            noArgCtor.setAccessible(true);
            jsonValue = noArgCtor.newInstance();

            java.lang.reflect.Field colField = JsonValue.class.getDeclaredField("col");
            colField.setAccessible(true);
            colField.setInt(jsonValue, 42);
        }

        // Verify that getCol() returns the column we set (42)
        assertEquals(42, jsonValue.getCol());
    }
}
