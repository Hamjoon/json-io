package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;

/**
 * Tests the {@link Injector#getName()} method.
 */
public class Injector_getName_5_SBUTest {

    // Simple class used only to obtain a Field instance for testing.
    private static class Dummy {
        public int myField;
    }

    /**
     * Create an instance of {@link Injector} using any constructor that contains a {@link Field}
     * parameter.  If the constructor has additional parameters they are filled with sensible
     * default values (null for reference types, {@code false} for {@code boolean}, {@code 0}
     * for numeric primitives, etc.).
     *
     * @param field the field that should be injected
     * @return a new {@link Injector} instance
     * @throws Exception if no suitable constructor can be found or instantiated
     */
    private static Injector createInjector(Field field) throws Exception {
        for (Constructor<?> ctor : Injector.class.getDeclaredConstructors()) {
            Class<?>[] paramTypes = ctor.getParameterTypes();

            // Look for a constructor that has a Field parameter (any position)
            int fieldPos = -1;
            for (int i = 0; i < paramTypes.length; i++) {
                if (paramTypes[i] == Field.class) {
                    fieldPos = i;
                    break;
                }
            }
            if (fieldPos == -1) {
                continue;               // this ctor does not accept a Field
            }

            // Build argument array with defaults, inserting the supplied field at the right spot
            Object[] args = new Object[paramTypes.length];
            for (int i = 0; i < paramTypes.length; i++) {
                if (i == fieldPos) {
                    args[i] = field;
                } else {
                    args[i] = defaultValue(paramTypes[i]);
                }
            }

            ctor.setAccessible(true);
            return (Injector) ctor.newInstance(args);
        }

        // If we get here no constructor with a Field parameter exists – fail fast.
        throw new NoSuchMethodException("No Injector constructor accepting a Field was found.");
    }

    /**
     * Returns a default value for the given type suitable for reflective invocation.
     *
     * @param type the parameter type
     * @return a default value (null, zero, false, etc.)
     */
    private static Object defaultValue(Class<?> type) {
        if (!type.isPrimitive()) {
            return null;
        }
        if (type == boolean.class) {
            return false;
        }
        if (type == byte.class) {
            return (byte) 0;
        }
        if (type == short.class) {
            return (short) 0;
        }
        if (type == int.class) {
            return 0;
        }
        if (type == long.class) {
            return 0L;
        }
        if (type == float.class) {
            return 0f;
        }
        if (type == double.class) {
            return 0d;
        }
        if (type == char.class) {
            return '\0';
        }
        // Should never reach here
        return null;
    }

    @Test
    public void testGetName() throws Exception {
        // Obtain the Field object we will inject.
        Field field = Dummy.class.getDeclaredField("myField");

        // Create an Injector instance using any constructor that can accept the Field.
        Injector injector = createInjector(field);

        // Verify that getName() returns the exact name of the underlying field.
        assertEquals("myField", injector.getName());
    }
}
