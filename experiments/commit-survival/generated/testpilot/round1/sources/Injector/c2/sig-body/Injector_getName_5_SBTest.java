package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import static org.junit.Assert.*;

public class Injector_getName_5_SBTest {

    // Simple class used only for obtaining a Field instance via reflection.
    private static class Dummy {
        // The field name we will verify is returned by Injector#getName()
        private String sampleField;
    }

    @Test
    public void testGetName() {
        try {
            // Obtain the Field object for Dummy.sampleField
            java.lang.reflect.Field field = Dummy.class.getDeclaredField("sampleField");

            // The Injector class in Json-io has a constructor that takes a Field (and optionally a target object).
            // Use reflection to find a suitable constructor (Field, Object) or (Field) and instantiate it.
            Injector injector;
            try {
                // Preferred constructor: Injector(Field, Object)
                java.lang.reflect.Constructor<Injector> ctor = Injector.class.getDeclaredConstructor(java.lang.reflect.Field.class, Object.class);
                ctor.setAccessible(true);
                injector = ctor.newInstance(field, null);
            } catch (NoSuchMethodException e) {
                // Fallback: Injector(Field) constructor
                java.lang.reflect.Constructor<Injector> ctor = Injector.class.getDeclaredConstructor(java.lang.reflect.Field.class);
                ctor.setAccessible(true);
                injector = ctor.newInstance(field);
            }

            // Verify that getName() returns the exact name of the field we supplied.
            assertEquals("sampleField", injector.getName());

        } catch (Exception e) {
            // Any unexpected exception should cause the test to fail.
            fail("Unexpected exception while testing Injector#getName(): " + e);
        }
    }
}
