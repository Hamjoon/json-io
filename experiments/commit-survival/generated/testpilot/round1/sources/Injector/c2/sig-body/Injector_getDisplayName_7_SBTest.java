package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class Injector_getDisplayName_7_SBTest {

    @Test
    public void testGetDisplayName() throws Exception {
        // Create an instance of Injector (uses the no‑arg constructor if present,
        // otherwise makes the first declared constructor accessible).
        Injector injector;
        try {
            injector = Injector.class.getDeclaredConstructor().newInstance();
        } catch (NoSuchMethodException e) {
            // Fallback: use any available constructor
            injector = (Injector) Injector.class.getDeclaredConstructors()[0].newInstance(new Object[0]);
        }

        // Access the private 'displayName' field via reflection.
        Field displayNameField = Injector.class.getDeclaredField("displayName");
        displayNameField.setAccessible(true);

        // 1. Verify normal value is returned.
        String expected = "TestDisplayName";
        displayNameField.set(injector, expected);
        assertEquals("The getDisplayName() method should return the value set in the private field.",
                     expected, injector.getDisplayName());

        // 2. Verify null handling.
        displayNameField.set(injector, null);
        assertNull("When the displayName field is null, getDisplayName() should return null.",
                   injector.getDisplayName());

        // 3. Verify empty string handling.
        displayNameField.set(injector, "");
        assertEquals("An empty string set in displayName should be returned unchanged.",
                     "", injector.getDisplayName());
    }
}
