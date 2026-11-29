package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.Arrays;

import static org.junit.Assert.*;

public class Injector_getDisplayName_7_SBTest {

    /**
     * Creates an instance of {@link Injector} without knowing its exact constructor signature.
     * The method looks for the first declared constructor, creates a suitable argument array
     * (using {@code null} for reference types and default values for primitives) and
     * invokes it via reflection.
     *
     * @return a usable {@code Injector} instance
     * @throws Exception if instantiation fails
     */
    private Injector createInjectorInstance() throws Exception {
        Constructor<?>[] constructors = Injector.class.getDeclaredConstructors();

        // Prefer a no‑arg constructor if it exists.
        for (Constructor<?> c : constructors) {
            if (c.getParameterCount() == 0) {
                c.setAccessible(true);
                return (Injector) c.newInstance();
            }
        }

        // Otherwise pick the first constructor and build a default argument list.
        Constructor<?> ctor = constructors[0];
        ctor.setAccessible(true);
        Class<?>[] paramTypes = ctor.getParameterTypes();
        Object[] args = new Object[paramTypes.length];

        for (int i = 0; i < paramTypes.length; i++) {
            Class<?> p = paramTypes[i];
            if (!p.isPrimitive()) {
                args[i] = null;
            } else if (p == boolean.class) {
                args[i] = false;
            } else if (p == byte.class) {
                args[i] = (byte) 0;
            } else if (p == short.class) {
                args[i] = (short) 0;
            } else if (p == int.class) {
                args[i] = 0;
            } else if (p == long.class) {
                args[i] = 0L;
            } else if (p == float.class) {
                args[i] = 0f;
            } else if (p == double.class) {
                args[i] = 0d;
            } else if (p == char.class) {
                args[i] = '\0';
            } else {
                // Should never happen, but keep the compiler happy.
                args[i] = null;
            }
        }

        return (Injector) ctor.newInstance(args);
    }

    @Test
    public void testGetDisplayName() throws Exception {
        // Obtain an Injector instance regardless of its constructor signature.
        Injector injector = createInjectorInstance();

        // Access the private 'displayName' field via reflection.
        Field displayNameField = Injector.class.getDeclaredField("displayName");
        displayNameField.setAccessible(true);

        // 1. Verify normal value is returned.
        String expected = "TestDisplayName";
        displayNameField.set(injector, expected);
        assertEquals(
                "The getDisplayName() method should return the value set in the private field.",
                expected,
                injector.getDisplayName()
        );

        // 2. Verify null handling.
        displayNameField.set(injector, null);
        assertNull(
                "When the displayName field is null, getDisplayName() should return null.",
                injector.getDisplayName()
        );

        // 3. Verify empty string handling.
        displayNameField.set(injector, "");
        assertEquals(
                "An empty string set in displayName should be returned unchanged.",
                "",
                injector.getDisplayName()
        );
    }
}
