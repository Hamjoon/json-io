package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link Injector#getUniqueFieldName()}.
 *
 * The test uses reflection to set the private {@code uniqueFieldName} field
 * to known values and verifies that the public accessor returns exactly those
 * values (including {@code null}).
 */
public class Injector_getUniqueFieldName_8_SBTest {

    @Test
    public void testGetUniqueFieldName() throws Exception {
        // Create an instance of Injector (assumes a public no‑arg constructor exists)
        Injector injector = new Injector();

        // Access the private field that backs getUniqueFieldName()
        Field uniqueField = Injector.class.getDeclaredField("uniqueFieldName");
        uniqueField.setAccessible(true);

        // 1. Verify normal (non‑null) value is returned correctly
        String expected = "myUniqueField";
        uniqueField.set(injector, expected);
        assertEquals("The getter should return the value set via reflection",
                     expected,
                     injector.getUniqueFieldName());

        // 2. Verify that a null value is returned as null
        uniqueField.set(injector, null);
        assertNull("The getter should return null when the underlying field is null",
                   injector.getUniqueFieldName());
    }
}
