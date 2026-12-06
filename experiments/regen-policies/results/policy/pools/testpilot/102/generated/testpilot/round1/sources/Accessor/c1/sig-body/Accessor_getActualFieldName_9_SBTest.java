package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link Accessor#getActualFieldName()}.
 */
public class Accessor_getActualFieldName_9_SBTest {

    // Simple class used only for reflection in the test.
    private static class Sample {
        // The field name we will verify.
        private String myField;
    }

    @Test
    public void testGetActualFieldName() throws Exception {
        // Obtain the Field object for Sample.myField
        Field field = Sample.class.getDeclaredField("myField");

        // Create an Accessor instance for that field.
        // The Accessor constructor is package‑private, but this test class lives in the same package.
        Accessor accessor = new Accessor(field);

        // Verify that getActualFieldName returns the exact name of the underlying field.
        assertEquals("myField", accessor.getActualFieldName());
    }
}
