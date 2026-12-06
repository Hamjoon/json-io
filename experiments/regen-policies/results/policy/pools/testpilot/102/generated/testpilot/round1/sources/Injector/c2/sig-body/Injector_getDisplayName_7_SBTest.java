package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;

public class Injector_getDisplayName_7_SBTest {

    @Test
    public void testGetDisplayName() throws Exception {
        // Obtain a no‑arg constructor (may be private) and create an instance
        Constructor<Injector> ctor = Injector.class.getDeclaredConstructor();
        ctor.setAccessible(true);
        Injector injector = ctor.newInstance();

        // 1. Verify the default value (should be null)
        assertNull("Display name should be null before it is set", injector.getDisplayName());

        // 2. Set the private field 'displayName' via reflection
        Field displayNameField = Injector.class.getDeclaredField("displayName");
        displayNameField.setAccessible(true);
        String expected = "TestDisplayName";
        displayNameField.set(injector, expected);

        // 3. Verify that getDisplayName returns the value we injected
        assertEquals("getDisplayName should return the value set via reflection",
                     expected, injector.getDisplayName());
    }
}
