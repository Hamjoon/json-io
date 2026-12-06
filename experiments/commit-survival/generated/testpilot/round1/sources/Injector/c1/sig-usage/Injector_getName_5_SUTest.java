package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Injector;
import com.cedarsoftware.io.JsonIoException;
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
        // Arrange – locate a constructor that can accept a name.
        Constructor<?>[] constructors = Injector.class.getDeclaredConstructors();
        Constructor<?> targetCtor = null;

        for (Constructor<?> ctor : constructors) {
            Class<?>[] params = ctor.getParameterTypes();
            // Look for a constructor whose first parameter is a String (the name)
            if (params.length >= 1 && params[0] == String.class) {
                targetCtor = ctor;
                break;
            }
        }

        assertNotNull("Unable to locate a suitable Injector constructor that accepts a name", targetCtor);
        targetCtor.setAccessible(true);

        // Use dummy values for the remaining parameters (type and value) if they exist.
        Object[] args = new Object[targetCtor.getParameterCount()];
        args[0] = "myTestName";                     // the name we want to verify
        for (int i = 1; i < args.length; i++) {
            Class<?> p = targetCtor.getParameterTypes()[i];
            // Provide a reasonable default for common parameter types
            if (p == Class.class) {
                args[i] = Object.class;
            } else if (p == Object.class) {
                args[i] = new Object();
            } else {
                // For any other type, use null (most constructors accept null for optional args)
                args[i] = null;
            }
        }

        // Act – create the Injector instance and retrieve its name.
        Injector injector = (Injector) targetCtor.newInstance(args);
        String actualName = injector.getName();

        // Assert – the name returned must match the one supplied to the constructor.
        assertEquals("Injector#getName() should return the name supplied at construction",
                     "myTestName", actualName);
    }
}
