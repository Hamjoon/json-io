package com.cedarsoftware.io.reflect;

import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class Injector_getDisplayName_7_SBTest {

    /**
     * Obtains an instance of {@link sun.misc.Unsafe} via reflection.
     */
    private static sun.misc.Unsafe getUnsafe() throws Exception {
        Field f = sun.misc.Unsafe.class.getDeclaredField("theUnsafe");
        f.setAccessible(true);
        return (sun.misc.Unsafe) f.get(null);
    }

    /**
     * Creates an instance of {@link Injector} without invoking any constructor.
     */
    private static Injector newInjectorInstance() throws Exception {
        sun.misc.Unsafe unsafe = getUnsafe();
        return (Injector) unsafe.allocateInstance(Injector.class);
    }

    @Test
    public void testGetDisplayName() throws Exception {
        // Create an instance of Injector without calling a constructor
        Injector injector = newInjectorInstance();

        // Access the private 'displayName' field
        Field displayNameField = Injector.class.getDeclaredField("displayName");
        displayNameField.setAccessible(true);

        // First scenario: set a non‑null display name and verify it is returned
        String expectedName = "TestDisplayName";
        displayNameField.set(injector, expectedName);
        assertEquals("The getDisplayName method should return the value set in the field",
                     expectedName, injector.getDisplayName());

        // Second scenario: set the display name to null and verify the method returns null
        displayNameField.set(injector, null);
        assertNull("The getDisplayName method should return null when the field is null",
                   injector.getDisplayName());
    }
}
