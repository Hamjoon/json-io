package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class MetaUtils_setFieldValue_13_STest {

    // Simple class with various kinds of fields to exercise MetaUtils#setFieldValue
    private static class Sample {
        private String instanceField = "initial";
        private static int staticField = 42;
    }

    @Test
    public void testSetFieldValue() throws Exception {
        // ----- Test instance (non‑static) field -----
        Sample sample = new Sample();
        Field instanceField = Sample.class.getDeclaredField("instanceField");
        // Ensure the field is not accessible initially (MetaUtils should handle this)
        assertFalse(instanceField.isAccessible());

        // Make the field accessible for MetaUtils (required for the current implementation)
        instanceField.setAccessible(true);

        // Set a new value via MetaUtils
        MetaUtils.setFieldValue(instanceField, sample, "changed");
        // Verify the field now holds the new value
        assertEquals("changed", instanceField.get(sample));

        // ----- Test static field -----
        Field staticField = Sample.class.getDeclaredField("staticField");
        // Ensure the field is not accessible initially
        assertFalse(staticField.isAccessible());

        // Make the static field accessible for MetaUtils
        staticField.setAccessible(true);

        // Set a new static value via MetaUtils (instance argument is ignored for static fields)
        MetaUtils.setFieldValue(staticField, null, 99);
        // Verify the static field now holds the new value
        assertEquals(99, staticField.getInt(null));

        // ----- Test setting null on an object field -----
        MetaUtils.setFieldValue(instanceField, sample, null);
        assertNull(instanceField.get(sample));
    }
}
