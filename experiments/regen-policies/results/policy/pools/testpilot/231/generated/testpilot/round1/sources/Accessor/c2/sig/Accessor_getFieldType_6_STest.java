package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link Accessor#getFieldType()}.
 */
public class Accessor_getFieldType_6_STest {

    // Simple class used to obtain a field for the test.
    private static class Sample {
        private String name;
    }

    @Test
    public void testGetFieldType() throws Exception {
        // Obtain the declared field "name" from the Sample class.
        Field field = Sample.class.getDeclaredField("name");

        // Create an Accessor for that field.  The Accessor constructor that
        // accepts a java.lang.reflect.Field is public in the json‑io library.
        Accessor accessor = new Accessor(field);

        // Verify that getFieldType returns the exact type of the field.
        Class<?> fieldType = accessor.getFieldType();

        assertEquals("Accessor should report the field's declared type",
                     String.class, fieldType);
    }
}
