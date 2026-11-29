package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link Accessor#getActualFieldName()}.
 */
public class Accessor_getActualFieldName_9_SBTest {

    @Test
    public void testGetActualFieldName() {
        // A simple class with a private field to reflect on.
        class Sample {
            private int myField;
        }

        try {
            // Obtain the Field object for the private field.
            Field field = Sample.class.getDeclaredField("myField");

            // Create an Accessor that wraps the field.
            Accessor accessor = new Accessor(field);

            // Verify that the accessor reports the correct field name.
            assertEquals("myField", accessor.getActualFieldName());
        } catch (NoSuchFieldException e) {
            fail("The test field 'myField' could not be found via reflection.");
        }
    }
}
