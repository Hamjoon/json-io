package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Injector;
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
        Injector intInjector = new Injector(intField, null);
        Injector stringInjector = new Injector(stringField, null);

        // Verify that getType() returns the exact declared type of the field.
        assertEquals("Injector should report int primitive type", int.class, intInjector.getType());
        assertEquals("Injector should report String reference type", String.class, stringInjector.getType());
    }
}
