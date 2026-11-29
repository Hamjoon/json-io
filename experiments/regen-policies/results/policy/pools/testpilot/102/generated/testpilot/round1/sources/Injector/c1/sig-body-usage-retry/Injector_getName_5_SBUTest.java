package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;

import static org.junit.Assert.*;

/**
 * Tests the {@link Injector#getName()} method.
 */
public class Injector_getName_5_SBUTest {

    // Simple class used only for obtaining a Field instance.
    private static class Sample {
        // The field name we will verify via Injector#getName()
        private String sampleField;
    }

    @Test
    public void testGetName() throws Exception {
        // Obtain the Field object for Sample.sampleField
        Field field = Sample.class.getDeclaredField("sampleField");

        // Find a constructor of Injector that can accept a Field (directly or via a super‑type).
        Constructor<?> injectorCtor = null;
        for (Constructor<?> c : Injector.class.getDeclaredConstructors()) {
            Class<?>[] params = c.getParameterTypes();
            if (params.length == 1 && params[0].isAssignableFrom(Field.class)) {
                injectorCtor = c;
                break;
            }
        }
        assertNotNull("No suitable Injector constructor found for Field", injectorCtor);
        injectorCtor.setAccessible(true);

        // Create the Injector instance.
        Injector injector = (Injector) injectorCtor.newInstance(field);

        // Verify that getName() simply returns the underlying field's name.
        assertEquals("sampleField", injector.getName());
    }
}
