package com.cedarsoftware.io.reflect;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link Injector#getType()}.
 */
public class Injector_getType_4_STest {

    // Simple class with fields of different types for reflection.
    private static class Sample {
        private int intField;
        private String stringField;
    }

    @Test
    public void testGetType() throws Exception {
        // Obtain the Field objects via reflection.
        Field intField = Sample.class.getDeclaredField("intField");
        Field stringField = Sample.class.getDeclaredField("stringField");

        // Create Injector instances for each field.
        // The Injector class does not have a two‑argument constructor.
        // Use the (Field, Object, String, String) constructor with dummy values for the
        // non‑essential parameters (target object, name, and description).
        Injector intInjector = new Injector(intField, null, null, null);
        Injector stringInjector = new Injector(stringField, null, null, null);

        // Verify that getType() returns the exact declared type of the field.
        assertEquals("Injector should report int primitive type", int.class, intInjector.getType());
        assertEquals("Injector should report String reference type", String.class, stringInjector.getType());
    }
}
