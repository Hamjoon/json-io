package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.JsonIoException;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;

/**
 * Tests the {@link Injector#getName()} method.
 */
public class Injector_getName_5_SBTest {

    /**
     * Verifies that {@code Injector#getName()} returns the exact name of the underlying
     * {@code java.lang.reflect.Field} that the injector was constructed with.
     */
    @Test
    public void testGetName() throws Exception {
        // --------------------------------------------------------------------
        // Arrange – create a dummy class with a known field name.
        // --------------------------------------------------------------------
        class Dummy {
            public String myTestField;
        }

        // Obtain the Field instance for the known field.
        Field field = Dummy.class.getDeclaredField("myTestField");

        // --------------------------------------------------------------------
        // Act – create an Injector instance using a constructor that accepts a Field.
        // The Json-io library provides several constructors; we locate the one whose
        // first parameter type is java.lang.reflect.Field.
        // --------------------------------------------------------------------
        Injector injector = null;
        for (Constructor<?> ctor : Injector.class.getDeclaredConstructors()) {
            Class<?>[] params = ctor.getParameterTypes();
            if (params.length > 0 && params[0] == Field.class) {
                ctor.setAccessible(true);
                // Most constructors also require a target object; we can safely pass null
                // because getName() does not depend on the target.
                Object[] args = new Object[params.length];
                args[0] = field;
                for (int i = 1; i < params.length; i++) {
                    // Fill remaining arguments with null or reasonable defaults.
                    if (params[i].isPrimitive()) {
                        // primitive defaults (0 / false)
                        if (params[i] == boolean.class) {
                            args[i] = false;
                        } else if (params[i] == byte.class ||
                                   params[i] == short.class ||
                                   params[i] == int.class ||
                                   params[i] == long.class) {
                            args[i] = 0;
                        } else if (params[i] == char.class) {
                            args[i] = '\0';
                        } else if (params[i] == float.class ||
                                   params[i] == double.class) {
                            args[i] = 0.0;
                        }
                    } else {
                        args[i] = null;
                    }
                }
                injector = (Injector) ctor.newInstance(args);
                break;
            }
        }

        // Ensure we successfully created an Injector.
        assertNotNull("Failed to locate a suitable Injector constructor", injector);

        // --------------------------------------------------------------------
        // Assert – getName() must return the exact field name.
        // --------------------------------------------------------------------
        String expectedName = "myTestField";
        String actualName = injector.getName();

        assertEquals("Injector#getName() did not return the expected field name",
                     expectedName, actualName);
    }
}
