package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link Accessor#createFieldAccessor(Field, String)}.
 */
public class Accessor_createFieldAccessor_1_STest {

    /** Simple POJO used for the test. */
    public static class Sample {
        private int number = 42;
    }

    @Test
    public void testCreateFieldAccessor() throws Exception {
        // Obtain the private field "number" from Sample
        Field field = Sample.class.getDeclaredField("number");
        // Create an accessor for the field; the unique name is arbitrary for the test
        Accessor accessor = Accessor.createFieldAccessor(field, "number$unique");

        // Verify that an accessor instance was created
        assertNotNull("Accessor should not be null", accessor);

        // Create a Sample instance and verify the accessor can read the initial value
        Sample sample = new Sample();
        Object initial = accessor.getValue(sample);
        assertEquals("Initial field value should be 42", 42, ((Integer) initial).intValue());

        // Use the accessor to change the field value
        accessor.setValue(sample, 99);

        // Verify that the field value was updated
        Object updated = accessor.getValue(sample);
        assertEquals("Updated field value should be 99", 99, ((Integer) updated).intValue());
    }
}
