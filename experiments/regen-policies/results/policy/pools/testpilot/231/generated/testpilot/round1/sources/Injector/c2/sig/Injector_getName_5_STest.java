package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;

/**
 * Tests the {@link Injector#getName()} method.
 */
public class Injector_getName_5_STest {

    // Simple class used to obtain a Method instance for Injector construction.
    private static class Dummy {
        public void dummyMethod() {}
    }

    @Test
    public void testGetName() throws Exception {
        // Obtain a Method instance to satisfy possible Injector constructors.
        Method dummyMethod = Dummy.class.getMethod("dummyMethod");

        // Find a constructor that can accept a Method and a String (the name).
        Constructor<?> targetCtor = null;
        for (Constructor<?> ctor : Injector.class.getDeclaredConstructors()) {
            Class<?>[] params = ctor.getParameterTypes();
            boolean hasMethod = false;
            boolean hasString = false;
            for (Class<?> p : params) {
                if (p == Method.class) hasMethod = true;
                if (p == String.class) hasString = true;
            }
            if (hasMethod && hasString) {
                targetCtor = ctor;
                break;
            }
        }

        // If no such constructor exists, fall back to any accessible constructor
        // that has at least one String parameter (the name).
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
        // the expected name for String parameters, and null for everything else.
        Class<?>[] paramTypes = targetCtor.getParameterTypes();
        Object[] args = new Object[paramTypes.length];
        String expectedName = "myTestInjectorName";

        for (int i = 0; i < paramTypes.length; i++) {
            if (paramTypes[i] == Method.class) {
                args[i] = dummyMethod;
            } else if (paramTypes[i] == String.class) {
                args[i] = expectedName;
            } else {
                args[i] = null; // other parameters (e.g., Class, Field) can be null for this test
            }
        }

        // Instantiate the Injector.
        Injector injector = (Injector) targetCtor.newInstance(args);

        // Verify that getName() returns the name we supplied.
        assertEquals("Injector#getName() should return the name supplied at construction",
                     expectedName, injector.getName());
    }
}
