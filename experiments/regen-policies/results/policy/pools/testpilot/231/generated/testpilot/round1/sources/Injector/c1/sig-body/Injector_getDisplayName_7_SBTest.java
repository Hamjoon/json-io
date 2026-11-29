package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;

public class Injector_getDisplayName_7_SBTest {

    @Test
    public void testGetDisplayName() throws Exception {
        // Create an instance of Injector using its no‑arg constructor (may be private)
        Constructor<Injector> ctor = Injector.class.getDeclaredConstructor();
        ctor.setAccessible(true);
        Injector injector = ctor.newInstance();

        // Set the private field 'displayName' to a non‑null value and verify the getter
        Field displayNameField = Injector.class.getDeclaredField("displayName");
        displayNameField.setAccessible(true);
        String expectedName = "TestDisplayName";
        displayNameField.set(injector, expectedName);
        assertEquals("Getter should return the value set via reflection", expectedName, injector.getDisplayName());

        // Set the field to null and verify the getter returns null
        displayNameField.set(injector, null);
        assertNull("Getter should return null when displayName field is null", injector.getDisplayName());
    }
}
