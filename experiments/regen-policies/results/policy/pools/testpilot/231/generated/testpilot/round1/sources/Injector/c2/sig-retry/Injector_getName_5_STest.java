package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Tests the {@link Injector#getName()} method.
 *
 * The original test failed with a {@code NullPointerException} because the
 * {@code Injector} implementation expects a non‑null {@code Field} instance.
 * This version supplies a dummy {@code Field} (in addition to the {@code Method}
 * and {@code String} arguments) so that {@code getName()} can safely operate.
 */
public class Injector_getName_5_STest {

    /** Simple class used to obtain a {@code Method} instance for {@code Injector} construction. */
    private static class Dummy {
        public void dummyMethod() {}
    }

    /** Simple class used to obtain a {@code Field} instance for {@code Injector} construction. */
    private static class DummyFieldHolder {
        public int dummyField;
    }

    @Test
    public void testGetName() throws Exception {
        // Obtain a Method instance to satisfy possible Injector constructors.
        Method dummyMethod = Dummy.class.getMethod("dummyMethod");

        // Obtain a Field instance to satisfy possible Injector constructors.
        Field dummyField = DummyFieldHolder.class.getDeclaredField("dummyField");

        // Find a constructor that can accept a Method, a String (the name) and a Field.
        Constructor<?> targetCtor = null;
        for (Constructor<?> ctor : Injector.class.getDeclaredConstructors()) {
            Class<?>[] params = ctor.getParameterTypes();
            boolean hasMethod = false;
            boolean hasString = false;
            boolean hasField  = false;
            for (Class<?> p : params) {
                if (p == Method.class) hasMethod = true;
                if (p == String.class) hasString = true;
                if (p == Field.class)  hasField  = true;
            }
            if (hasMethod && hasString && hasField) {
                targetCtor = ctor;
                break;
            }
        }

        // If no such constructor exists, fall back to any constructor that has at
        // least a String parameter (the name) and a Field parameter.
        if (targetCtor == null) {
            for (Constructor<?> ctor : Injector.class.getDeclaredConstructors()) {
                boolean hasString = false;
                boolean hasField  = false;
                for (Class<?> p : ctor.getParameterTypes()) {
                    if (p == String.class) hasString = true;
                    if (p == Field.class)  hasField  = true;
                }
                if (hasString && hasField) {
                    targetCtor = ctor;
                    break;
                }
            }
        }

        // If still not found, just pick any constructor that has a String parameter.
        if (targetCtor == null) {
            for (Constructor<?> ctor : Injector.class.getDeclaredConstructors()) {
                for (Class<?> p : ctor.getParameterTypes()) {
                    if (p == String.class) {
                        targetCtor = ctor;
                        break;
                    }
                }
                if (targetCtor != null) break;
            }
        }

        assertNotNull("Unable to locate a suitable Injector constructor", targetCtor);
        targetCtor.setAccessible(true);

        // Build argument list: supply dummyMethod for Method parameters,
        // dummyField for Field parameters, the expected name for String parameters,
        // and null for everything else.
        Class<?>[] paramTypes = targetCtor.getParameterTypes();
        Object[] args = new Object[paramTypes.length];
        String expectedName = "myTestInjectorName";

        for (int i = 0; i < paramTypes.length; i++) {
            if (paramTypes[i] == Method.class) {
                args[i] = dummyMethod;
            } else if (paramTypes[i] == Field.class) {
                args[i] = dummyField;
            } else if (paramTypes[i] == String.class) {
                args[i] = expectedName;
            } else {
                args[i] = null; // other parameters (e.g., Class, other reflective objects) can be null for this test
            }
        }

        // Instantiate the Injector.
        Injector injector = (Injector) targetCtor.newInstance(args);

        // Verify that getName() returns the name we supplied.
        assertEquals("Injector#getName() should return the name supplied at construction",
                     expectedName, injector.getName());
    }
}
