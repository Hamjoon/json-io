package com.cedarsoftware.io.reflect;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;

/**
 * Tests for {@link Accessor#getUniqueFieldName()}.
 */
public class Accessor_getUniqueFieldName_10_STest {

    // Simple class used to obtain a known Field instance.
    private static class Sample {
        public int myField;
    }

    @Test
    public void testGetUniqueFieldName() throws Exception {
        // Obtain the Field object for Sample.myField
        Field sampleField = Sample.class.getDeclaredField("myField");

        // Accessor does not have a public no‑arg constructor, but it does have a
        // constructor that accepts a Field (may be private). Use reflection to
        // instantiate it directly.
        Constructor<Accessor> ctor = Accessor.class.getDeclaredConstructor(Field.class);
        ctor.setAccessible(true);
        Accessor accessor = ctor.newInstance(sampleField);

        // Call the method under test.
        String uniqueName = accessor.getUniqueFieldName();

        // Verify that a non‑null, non‑empty string is returned and that it contains the
        // original field name. This matches the contract of getUniqueFieldName() which
        // should uniquely identify the field.
        assertNotNull("Unique field name should not be null", uniqueName);
        assertFalse("Unique field name should not be empty", uniqueName.isEmpty());
        assertThat("Unique field name should contain the original field name",
                uniqueName, Matchers.containsString("myField"));
    }
}
