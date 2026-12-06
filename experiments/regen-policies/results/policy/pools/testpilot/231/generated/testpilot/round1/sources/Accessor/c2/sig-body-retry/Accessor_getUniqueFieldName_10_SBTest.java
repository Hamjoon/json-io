package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.lang.reflect.Constructor;

/**
 * Tests for {@link Accessor#getUniqueFieldName()}.
 */
public class Accessor_getUniqueFieldName_10_SBTest {

    /** Simple class used only to obtain a {@link Field} instance for the Accessor constructor. */
    private static class Dummy {
        private String dummy;
    }

    @Test
    public void testGetUniqueFieldName() throws Exception {
        // Obtain a Field to pass to Accessor's constructor.
        // The real Accessor implementation provides a constructor that accepts a Field.
        Field dummyField = Dummy.class.getDeclaredField("dummy");

        // Access the (likely non‑public) constructor that takes a Field and make it accessible.
        Constructor<Accessor> ctor = Accessor.class.getDeclaredConstructor(Field.class);
        ctor.setAccessible(true);
        Accessor accessor = ctor.newInstance(dummyField);

        // By default the unique field name should be null.
        assertNull("uniqueFieldName should be null before it is set",
                accessor.getUniqueFieldName());

        // Use reflection to set the private field 'uniqueFieldName' to a known value.
        Field uniqueField = Accessor.class.getDeclaredField("uniqueFieldName");
        uniqueField.setAccessible(true);
        String expected = "myUniqueFieldName";
        uniqueField.set(accessor, expected);

        // Verify that the getter returns the value we injected.
        assertEquals("Getter should return the value assigned to the private field",
                expected, accessor.getUniqueFieldName());
    }
}
