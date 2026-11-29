package com.cedarsoftware.io.reflect;

import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;

import static org.junit.Assert.*;

/**
 * Tests for {@link Injector#getName()}.
 *
 * The original test failed because {@link Injector} does not expose a public
 * no‑argument constructor.  This version creates an instance using the first
 * available (non‑public) constructor, supplying sensible dummy arguments.
 * Afterwards the private {@code name} field is manipulated via reflection to
 * verify the behaviour of {@code getName()} for both non‑null and null values.
 */
public class Injector_getName_5_SUTest {

    /** Simple class used only to obtain a {@link Field} instance for the Injector ctor. */
    private static class Dummy {
        public String myField;
    }

    @Test
    public void testGetName() throws Exception {
        // --------------------------------------------------------------------
        // 1️⃣  Build an Injector instance using its (non‑public) constructor.
        // --------------------------------------------------------------------
        // Obtain a Field object that can be passed to the constructor.
        Field dummyField = Dummy.class.getDeclaredField("myField");

        // Find the first declared constructor (there is no public no‑arg ctor).
        Constructor<?> ctor = Injector.class.getDeclaredConstructors()[0];
        ctor.setAccessible(true);

        // Prepare arguments matching the constructor's parameter types.
        Class<?>[] paramTypes = ctor.getParameterTypes();
        Object[] args = new Object[paramTypes.length];
        for (int i = 0; i < paramTypes.length; i++) {
            if (paramTypes[i] == String.class) {
                // Use the expected name for the first test scenario.
                args[i] = "myField";
            } else if (paramTypes[i] == Field.class) {
                args[i] = dummyField;
            } else {
                // For any other parameter type (e.g., Object, boolean) use a safe default.
                args[i] = null;
            }
        }

        // Create the Injector instance.
        Injector injector = (Injector) ctor.newInstance(args);

        // --------------------------------------------------------------
        // 2️⃣  Verify that getName() returns the value set via the ctor.
        // --------------------------------------------------------------
        assertEquals("Injector should return the name supplied to its constructor",
                     "myField", injector.getName());

        // --------------------------------------------------------------
        // 3️⃣  Manipulate the private 'name' field directly and re‑verify.
        // --------------------------------------------------------------
        Field nameField = Injector.class.getDeclaredField("name");
        nameField.setAccessible(true);

        // Scenario 1 – non‑null name (already verified, but repeat for clarity).
        nameField.set(injector, "myField");
        assertEquals("Injector should return the name that was set via reflection",
                     "myField", injector.getName());

        // Scenario 2 – null name.
        nameField.set(injector, null);
        assertNull("Injector should return null when the internal name field is null",
                   injector.getName());
    }
}
