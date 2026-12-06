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

    @Test
    public void testGetName() throws Exception {
        // Obtain the Field object we will inject.
        Field field = Dummy.class.getDeclaredField("myField");

        // Try to create an Injector instance using a constructor that accepts a Field.
        Injector injector = null;
        for (Constructor<?> ctor : Injector.class.getDeclaredConstructors()) {
            Class<?>[] params = ctor.getParameterTypes();
            if (params.length == 1 && params[0] == Field.class) {
                ctor.setAccessible(true);
                injector = (Injector) ctor.newInstance(field);
                break;
            }
        }

        // If no such constructor exists, fall back to a no‑arg constructor and set the private
        // 'field' member via reflection.
        if (injector == null) {
            Constructor<Injector> noArg = Injector.class.getDeclaredConstructor();
            noArg.setAccessible(true);
            injector = noArg.newInstance();

            Field injectorField = Injector.class.getDeclaredField("field");
            injectorField.setAccessible(true);
            injectorField.set(injector, field);
        }

        // Verify that getName() returns the exact name of the underlying field.
        assertEquals("myField", injector.getName());
    }
}
