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
        // Create an instance of Accessor via reflection (uses the no‑arg constructor if present)
        Accessor accessor = Accessor.class.getDeclaredConstructor().newInstance();

        // By default the unique field name should be null
        assertNull("uniqueFieldName should be null before it is set", accessor.getUniqueFieldName());

        // Use reflection to set the private field 'uniqueFieldName' to a known value
        Field uniqueField = Accessor.class.getDeclaredField("uniqueFieldName");
        uniqueField.setAccessible(true);
        String expected = "myUniqueFieldName";
        uniqueField.set(accessor, expected);

        // Verify that the getter returns the value we injected
        assertEquals("Getter should return the value assigned to the private field",
                     expected, accessor.getUniqueFieldName());
    }
}
