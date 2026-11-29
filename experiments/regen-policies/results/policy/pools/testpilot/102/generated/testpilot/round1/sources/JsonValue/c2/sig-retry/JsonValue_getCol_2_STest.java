package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;

/**
 * Tests the {@link JsonValue#getCol()} method.
 *
 * The original test tried to instantiate {@code JsonValue} directly, but
 * {@code JsonValue} is an abstract class in the json‑io library, which caused
 * an {@link InstantiationException}.  The fix is to instantiate a concrete
 * subclass (e.g. {@link JsonObject}) that inherits the {@code getCol()} method.
 * The test then uses reflection to set the private column field and verifies
 * that {@code getCol()} returns the injected value.
 */
public class JsonValue_getCol_2_STest {

    @Test
    public void testGetCol() throws Exception {
        // --------------------------------------------------------------------
        // 1. Choose a concrete subclass of JsonValue.
        //    JsonObject is a public concrete implementation in the library.
        // --------------------------------------------------------------------
        Class<? extends JsonValue> concreteClass = JsonObject.class;

        // --------------------------------------------------------------------
        // 2. Obtain a constructor (any) and create an instance.
        //    Most concrete JsonValue subclasses have a no‑arg constructor,
        //    but we fall back to the first declared constructor if needed.
        // --------------------------------------------------------------------
        Constructor<?> ctor;
        try {
            ctor = concreteClass.getDeclaredConstructor();
        } catch (NoSuchMethodException e) {
            // No no‑arg constructor – use the first declared one.
            ctor = concreteClass.getDeclaredConstructors()[0];
        }
        ctor.setAccessible(true);

        // Build a dummy argument list that matches the chosen constructor.
        Object[] args = new Object[ctor.getParameterCount()];
        for (int i = 0; i < args.length; i++) {
            Class<?> p = ctor.getParameterTypes()[i];
            if (p.isPrimitive()) {
                if (p == boolean.class) {
                    args[i] = false;
                } else if (p == char.class) {
                    args[i] = '\0';
                } else {
                    args[i] = 0;
                }
            } else {
                args[i] = null;
            }
        }

        JsonValue jsonValue = (JsonValue) ctor.newInstance(args);

        // --------------------------------------------------------------------
        // 3. Force‑set the private column field to a known value.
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
        // 4. Verify that getCol() returns the value we injected.
        // --------------------------------------------------------------------
        assertEquals("JsonValue#getCol() should return the column that was set",
                     expectedCol, jsonValue.getCol());
    }
}
