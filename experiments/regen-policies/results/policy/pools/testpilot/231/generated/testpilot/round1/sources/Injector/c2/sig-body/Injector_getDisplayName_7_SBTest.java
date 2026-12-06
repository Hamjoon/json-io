package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;

public class Injector_getDisplayName_7_SBTest {

    @Test
    public void testGetDisplayName() throws Exception {
        // Create an instance of Injector using a no‑arg constructor (may be private)
        Constructor<Injector> ctor = Injector.class.getDeclaredConstructor();
        ctor.setAccessible(true);
        Injector injector = ctor.newInstance();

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
