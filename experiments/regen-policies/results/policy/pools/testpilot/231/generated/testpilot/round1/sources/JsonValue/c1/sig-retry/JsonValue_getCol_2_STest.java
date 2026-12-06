package com.cedarsoftware.io;

import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

import static org.junit.Assert.*;

/**
 * Tests the {@link JsonValue#getCol()} method.
 *
 * The original test tried to instantiate {@code JsonValue} directly, but
 * {@code JsonValue} is an abstract class, which results in an
 * {@code InstantiationException}.  The fix creates an instance of a concrete
 * subclass (currently {@code JsonObject} or {@code JsonArray}) and then uses
 * reflection to set the private column field.  The test then verifies that
 * {@code getCol()} returns the injected value.
 */
public class JsonValue_getCol_2_STest {

    @Test
    public void testGetCol() throws Exception {
        // --------------------------------------------------------------------
        // 1. Find a concrete (non‑abstract) subclass of JsonValue that we can
        //    instantiate.  JsonObject and JsonArray are the two known concrete
        //    implementations in the library.
        // --------------------------------------------------------------------
        Class<?> concreteClass = null;
        for (Class<?> candidate : new Class<?>[]{JsonObject.class, JsonArray.class}) {
            if (candidate != null &&
                JsonValue.class.isAssignableFrom(candidate) &&
                !Modifier.isAbstract(candidate.getModifiers())) {
                concreteClass = candidate;
                break;
            }
        }
        assertNotNull("No concrete subclass of JsonValue found", concreteClass);

        // --------------------------------------------------------------------
        // 2. Use the first declared constructor (regardless of visibility) and
        //    build a dummy argument list that matches its parameter types.
        // --------------------------------------------------------------------
        Constructor<?> ctor = concreteClass.getDeclaredConstructors()[0];
        ctor.setAccessible(true);

        Object[] args = new Object[ctor.getParameterCount()];
        Class<?>[] paramTypes = ctor.getParameterTypes();
        for (int i = 0; i < paramTypes.length; i++) {
            Class<?> p = paramTypes[i];
            if (p.isPrimitive()) {
                if (p == boolean.class) {
                    args[i] = false;
                } else if (p == char.class) {
                    args[i] = '\0';
                } else {
                    args[i] = 0; // works for int, long, short, byte, float, double
                }
            } else {
                args[i] = null; // object reference
            }
        }

        // --------------------------------------------------------------------
        // 3. Create the instance.
        // --------------------------------------------------------------------
        JsonValue jsonValue = (JsonValue) ctor.newInstance(args);

        // --------------------------------------------------------------------
        // 4. Force‑set the private column field to a known value.
        //    The field is called "col" in the source; if it is named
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
        // 5. Verify that getCol() returns the value we injected.
        // --------------------------------------------------------------------
        assertEquals("JsonValue#getCol() should return the column that was set",
                     expectedCol, jsonValue.getCol());
    }
}
