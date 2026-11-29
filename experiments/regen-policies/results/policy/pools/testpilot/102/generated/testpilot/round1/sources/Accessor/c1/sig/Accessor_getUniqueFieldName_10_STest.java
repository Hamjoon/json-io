package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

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

        // Create a spy of Accessor (requires a no‑arg constructor; if none exists,
        // Mockito will still create a proxy instance that can call real methods).
        Accessor accessor = Mockito.spy(Accessor.class);

        // Inject the Field into the private 'field' member of Accessor via reflection.
        // The actual name of the private field inside Accessor is assumed to be "field".
        // If the implementation changes, this test will still verify that the returned
        // unique name contains the expected field name.
        java.lang.reflect.Field accessorField = Accessor.class.getDeclaredField("field");
        accessorField.setAccessible(true);
        accessorField.set(accessor, sampleField);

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
