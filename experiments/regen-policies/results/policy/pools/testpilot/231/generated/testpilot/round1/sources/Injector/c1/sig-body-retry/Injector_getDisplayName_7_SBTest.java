package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;

public class Injector_getDisplayName_7_SBTest {

    @Test
    public void testGetDisplayName() throws Exception {
        // Obtain any declared constructor (Injector does not have a public no‑arg constructor)
        Constructor<?>[] constructors = Injector.class.getDeclaredConstructors();
        assertTrue("Injector should have at least one constructor", constructors.length > 0);
        Constructor<?> ctor = constructors[0];
        ctor.setAccessible(true);

        // Prepare arguments – use null for all parameters (most Injector constructors accept nulls)
        Class<?>[] paramTypes = ctor.getParameterTypes();
        Object[] args = new Object[paramTypes.length];
        for (int i = 0; i < paramTypes.length; i++) {
            args[i] = null;
        }

        // Create the Injector instance
        Injector injector = (Injector) ctor.newInstance(args);

        // Set the private field 'displayName' to a non‑null value and verify the getter
        Field displayNameField = Injector.class.getDeclaredField("displayName");
        displayNameField.setAccessible(true);
        String expectedName = "TestDisplayName";
        displayNameField.set(injector, expectedName);
        assertEquals("Getter should return the value set via reflection",
                expectedName, injector.getDisplayName());

        // Set the field to null and verify the getter returns null
        displayNameField.set(injector, null);
        assertNull("Getter should return null when displayName field is null",
                injector.getDisplayName());
    }
}
