package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;

/**
 * Tests the {@link Injector#getName()} method.
 */
public class Injector_getName_5_SBTest {

    // Simple class used only to obtain a Field instance for testing.
    private static class Dummy {
        public int myTestField;
    }

    @Test
    public void testGetName() throws Exception {
        // Obtain the Field object we will inject.
        Field targetField = Dummy.class.getDeclaredField("myTestField");

        // Create an Injector instance via its no‑arg constructor (if it exists).
        // If Injector does not have a public no‑arg constructor, we force access.
        Constructor<Injector> ctor = Injector.class.getDeclaredConstructor();
        ctor.setAccessible(true);
        Injector injector = ctor.newInstance();

        // Inject the Field into the Injector instance by setting the private 'field' member.
        Field injectorField = Injector.class.getDeclaredField("field");
        injectorField.setAccessible(true);
        injectorField.set(injector, targetField);

        // Verify that getName() returns the exact name of the underlying field.
        String name = injector.getName();
        assertEquals("myTestField", name);
    }
}
