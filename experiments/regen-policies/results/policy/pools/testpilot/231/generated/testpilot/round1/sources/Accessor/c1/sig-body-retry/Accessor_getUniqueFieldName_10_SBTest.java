package com.cedarsoftware.io.reflect;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;

/**
 * Tests for {@link Accessor#getUniqueFieldName()}.
 */
public class Accessor_getUniqueFieldName_10_SBTest {

    /**
     * Simple dummy class used only to obtain a {@link Field} instance that can be
     * passed to {@link Accessor}'s package‑private constructor.
     */
    private static class Dummy {
        public String myTestField;
    }

    @Test
    public void testGetUniqueFieldName() throws Exception {
        // Obtain a Field instance from the dummy class – this is what Accessor expects.
        Field dummyField = Dummy.class.getDeclaredField("myTestField");

        // Find the (package‑private) constructor that takes a Field.
        Constructor<Accessor> ctor = Accessor.class.getDeclaredConstructor(Field.class);
        ctor.setAccessible(true);

        // Create an Accessor instance using the constructor we just located.
        Accessor accessor = ctor.newInstance(dummyField);

        // Access the private field that backs getUniqueFieldName()
        Field uniqueField = Accessor.class.getDeclaredField("uniqueFieldName");
        uniqueField.setAccessible(true);

        // 1. Verify that the getter returns the value we set.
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
