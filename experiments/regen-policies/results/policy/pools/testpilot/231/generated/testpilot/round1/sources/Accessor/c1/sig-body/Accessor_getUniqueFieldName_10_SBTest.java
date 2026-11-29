package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link Accessor#getUniqueFieldName()}.
 */
public class Accessor_getUniqueFieldName_10_SBTest {

    @Test
    public void testGetUniqueFieldName() throws Exception {
        // Create an instance of Accessor using the no‑arg constructor (may be package‑private/protected)
        Accessor accessor = Accessor.class.getDeclaredConstructor().newInstance();

        // Access the private field that backs getUniqueFieldName()
        Field uniqueField = Accessor.class.getDeclaredField("uniqueFieldName");
        uniqueField.setAccessible(true);

        // 1. Verify that the method returns the value we set.
        String expected = "myTestField";
        uniqueField.set(accessor, expected);
        assertEquals("The getter should return the value assigned to uniqueFieldName",
                     expected, accessor.getUniqueFieldName());

        // 2. Verify that a null value is handled correctly.
        uniqueField.set(accessor, null);
        assertNull("The getter should return null when uniqueFieldName is null",
                   accessor.getUniqueFieldName());
    }
}
