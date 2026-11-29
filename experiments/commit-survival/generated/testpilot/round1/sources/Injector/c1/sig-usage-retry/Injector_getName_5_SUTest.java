package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Constructor;

/**
 * Tests the {@link Injector#getName()} method.
 *
 * The {@code Injector} class does not expose a public constructor that directly
 * takes a name, so the test discovers a suitable constructor via reflection.
 * The test then creates an instance with a known name and verifies that
 * {@code getName()} returns exactly that name.
 */
public class Injector_getName_5_SUTest {

    @Test
    public void testGetName() throws Exception {
        // --------------------------------------------------------------
        // 1. Locate a constructor that has a String parameter (the name)
        // --------------------------------------------------------------
        Constructor<?>[] constructors = Injector.class.getDeclaredConstructors();
        Constructor<?> targetCtor = null;
        int nameParamIndex = -1;                     // position of the String argument

        for (Constructor<?> ctor : constructors) {
            Class<?>[] params = ctor.getParameterTypes();
            for (int i = 0; i < params.length; i++) {
                if (params[i] == String.class) {
                    targetCtor = ctor;
                    nameParamIndex = i;
                    break;
                }
            }
            if (targetCtor != null) {
                break;
            }
        }

        assertNotNull(
                "Unable to locate a suitable Injector constructor that accepts a name",
                targetCtor);
        assertTrue("Constructor must contain a String parameter", nameParamIndex >= 0);

        targetCtor.setAccessible(true);

        // --------------------------------------------------------------
        // 2. Build argument list – set the name argument, supply defaults
        // --------------------------------------------------------------
        Object[] args = new Object[targetCtor.getParameterCount()];
        for (int i = 0; i < args.length; i++) {
            if (i == nameParamIndex) {
                args[i] = "myTestName";                     // the name we want to verify
                continue;
            }

            Class<?> p = targetCtor.getParameterTypes()[i];
            if (p == Class.class) {
                args[i] = Object.class;                     // reasonable default for Class
            } else if (p == Object.class) {
                args[i] = new Object();                      // generic placeholder
            } else {
                args[i] = null;                              // most constructors accept null for optional args
            }
        }

        // --------------------------------------------------------------
        // 3. Create the Injector instance and verify the name
        // --------------------------------------------------------------
        Injector injector = (Injector) targetCtor.newInstance(args);
        String actualName = injector.getName();

        assertEquals(
                "Injector#getName() should return the name supplied at construction",
                "myTestName",
                actualName);
    }
}
