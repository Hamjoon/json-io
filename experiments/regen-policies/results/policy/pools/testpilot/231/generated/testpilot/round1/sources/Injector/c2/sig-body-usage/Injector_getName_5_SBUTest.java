package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;

/**
 * Tests the {@link Injector#getName()} method.
 *
 * The test creates a real {@link Field} instance from a simple inner class,
 * then uses reflection to locate a constructor of {@code Injector} that
 * accepts a {@code Field} (or any constructor that can be satisfied with a
 * {@code Field} and nulls for the remaining parameters).  After constructing
 * the {@code Injector}, the test asserts that {@code getName()} returns the
 * underlying field's name.
 */
public class Injector_getName_5_SBUTest {

    // Simple class used only to obtain a real java.lang.reflect.Field instance.
    private static class Sample {
        public String myField;
    }

    @Test
    public void testGetName() throws Exception {
        // Obtain the Field object for Sample.myField
        Field field = Sample.class.getDeclaredField("myField");
        assertNotNull("Field should not be null", field);

        // Find a constructor of Injector that can accept the Field.
        Constructor<?> injectorCtor = null;
        for (Constructor<?> c : Injector.class.getDeclaredConstructors()) {
            Class<?>[] params = c.getParameterTypes();
            boolean canUse = false;
            for (Class<?> p : params) {
                if (p.equals(Field.class)) {
                    canUse = true;
                    break;
                }
            }
            if (canUse) {
                injectorCtor = c;
                break;
            }
        }
        assertNotNull("No suitable Injector constructor found that accepts a Field", injectorCtor);
        injectorCtor.setAccessible(true);

        // Build argument list: place the real Field where required, null elsewhere.
        Object[] args = new Object[injectorCtor.getParameterCount()];
        Class<?>[] paramTypes = injectorCtor.getParameterTypes();
        for (int i = 0; i < paramTypes.length; i++) {
            if (paramTypes[i].equals(Field.class)) {
                args[i] = field;
            } else {
                args[i] = null; // other parameters (e.g., target, value) are not needed for getName()
            }
        }

        // Instantiate the Injector
        Injector injector = (Injector) injectorCtor.newInstance(args);
        assertNotNull("Injector instance should be created", injector);

        // Verify that getName() returns the underlying field's name.
        String name = injector.getName();
        assertEquals("myField", name);
    }
}
