package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.lang.reflect.Field;
import java.lang.invoke.MethodHandle;

/**
 * Tests the {@link Accessor#getActualFieldName()} method.
 */
public class Accessor_getActualFieldName_9_SBTest {

    // Simple class used only for obtaining a reflective Field instance.
    private static class Sample {
        // The field name we will verify is returned by Accessor#getActualFieldName().
        private String testField;
    }

    @Test
    public void testGetActualFieldName() throws Exception {
        // Obtain the Field object for Sample.testField.
        Field field = Sample.class.getDeclaredField("testField");

        // Construct the Accessor with the reflective Field.
        // The Accessor constructor requires additional parameters; we provide
        // null/false values for those that are irrelevant to this test.
        Accessor accessor = new Accessor(
                field,               // the field itself
                null,                // MethodHandle (not needed here)
                null,                // getter name (not needed)
                null,                // setter name (not needed)
                false,               // isGetter flag
                false);              // isSetter flag

        // Verify that getActualFieldName returns the exact name of the underlying field.
        assertThat(accessor.getActualFieldName(), Matchers.is("testField"));
    }
}
