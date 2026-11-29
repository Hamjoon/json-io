package com.cedarsoftware.io.reflect;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link Accessor#createFieldAccessor(Field, String)}.
 */
public class Accessor_createFieldAccessor_1_STest {

    // Simple test bean with a private field.
    private static class TestBean {
        private int value = 0;
    }

    @Test
    public void testCreateFieldAccessor() throws Exception {
        // Obtain the private field via reflection.
        Field field = TestBean.class.getDeclaredField("value");

        // Create an Accessor for the field.
        Accessor accessor = Accessor.createFieldAccessor(field, "uniqueFieldName");

        // Verify that the accessor can read and write the private field.
        TestBean bean = new TestBean();

        // Initial value should be the default (0).
        assertEquals(Integer.valueOf(0), accessor.getValue(bean));

        // Set a new value using the accessor.
        accessor.setValue(bean, 123);

        // Retrieve the value again and verify it was updated.
        assertEquals(Integer.valueOf(123), accessor.getValue(bean));

        // Ensure that the accessor's unique name is stored (toString contains it).
        // This is a lightweight sanity check; the exact format is not mandated.
        assertTrue(accessor.toString().contains("uniqueFieldName"));
    }
}
