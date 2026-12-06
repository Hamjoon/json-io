package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class MetaUtils_setFieldValue_13_STest {

    /** 
     * Simple class used for testing MetaUtils.setFieldValue. 
     * Declared as a static nested class so it is not a local/anonymous class,
     * which allows MetaUtils to access its fields without requiring a ClassFactory.
     */
    private static class Sample {
        private String name;
        private static int counter;
    }

    @Test
    public void testSetFieldValue() throws Exception {
        // ----- Test instance field -----
        Sample sample = new Sample();
        Field nameField = Sample.class.getDeclaredField("name");
        // Make the field accessible for the test; MetaUtils will also be able to set it.
        nameField.setAccessible(true);
        MetaUtils.setFieldValue(nameField, sample, "testName");
        assertEquals("testName", nameField.get(sample));

        // ----- Test static field -----
        Field counterField = Sample.class.getDeclaredField("counter");
        counterField.setAccessible(true);
        // For static fields the target instance is ignored; we pass null.
        MetaUtils.setFieldValue(counterField, null, 42);
        assertEquals(42, counterField.getInt(null));

        // ----- Test setting a field to null -----
        MetaUtils.setFieldValue(nameField, sample, null);
        assertNull(nameField.get(sample));
    }
}
