package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;

/**
 * Tests the {@link JsonValue#getCol()} method.
 */
public class JsonValue_getCol_2_STest {

    @Test
    public void testGetCol() throws Exception {
        // --------------------------------------------------------------------
        // 1. Create a JsonValue instance using the first available constructor,
        //    regardless of its visibility or parameter list.
        // --------------------------------------------------------------------
        Constructor<?>[] ctors = JsonValue.class.getDeclaredConstructors();
        assertTrue("JsonValue must have at least one constructor", ctors.length > 0);
        Constructor<?> ctor = ctors[0];
        ctor.setAccessible(true);

        // Build a dummy argument list that matches the constructor signature.
        Object[] args = new Object[ctor.getParameterCount()];
        for (int i = 0; i < args.length; i++) {
            Class<?> p = ctor.getParameterTypes()[i];
            if (p.isPrimitive()) {
                // Primitive defaults – 0 works for int, long, short, byte, char, boolean.
                if (p == boolean.class) {
                    args[i] = false;
                } else if (p == char.class) {
                    args[i] = '\0';
                } else {
                    args[i] = 0;
                }
            } else {
                args[i] = null; // object reference
            }
        }

        JsonValue jsonValue = (JsonValue) ctor.newInstance(args);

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
