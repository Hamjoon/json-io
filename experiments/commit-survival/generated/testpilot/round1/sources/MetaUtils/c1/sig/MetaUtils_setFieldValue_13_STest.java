package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class MetaUtils_setFieldValue_13_STest {

    @Test
    public void testSetFieldValue() throws Exception {
        // Simple class with a private instance field and a private static field
        class Sample {
            private String name;
            private static int counter;
        }

        // ----- Test instance field -----
        Sample sample = new Sample();
        Field nameField = Sample.class.getDeclaredField("name");

        // Use MetaUtils to set the private instance field
        MetaUtils.setFieldValue(nameField, sample, "testName");

        // Verify that the field was set correctly
        nameField.setAccessible(true);
        assertEquals("testName", nameField.get(sample));

        // ----- Test static field -----
        Field counterField = Sample.class.getDeclaredField("counter");

        // Use MetaUtils to set the private static field (instance argument is ignored for static fields)
        MetaUtils.setFieldValue(counterField, null, 42);

        // Verify that the static field was set correctly
        counterField.setAccessible(true);
        assertEquals(42, counterField.getInt(null));

        // ----- Test setting a field to null -----
        MetaUtils.setFieldValue(nameField, sample, null);
        assertNull(nameField.get(sample));
    }
}
