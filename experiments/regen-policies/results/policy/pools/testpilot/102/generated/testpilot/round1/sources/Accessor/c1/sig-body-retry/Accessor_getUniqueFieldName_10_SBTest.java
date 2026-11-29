package com.cedarsoftware.io.reflect;

import java.lang.invoke.MethodHandle;
import org.junit.Test;
import static org.junit.Assert.*;

public class Accessor_getUniqueFieldName_10_SBTest {

    /**
     * Simple concrete subclass of Accessor that forwards the {@code uniqueFieldName}
     * to the superclass constructor. All other constructor arguments are set to
     * {@code null} or {@code false} because they are irrelevant for this test.
     */
    private static class TestAccessor extends Accessor {
        TestAccessor(String uniqueName) {
            // Accessor(Field field, MethodHandle methodHandle,
            //          String name, String uniqueFieldName,
            //          boolean something1, boolean something2)
            super(null, null, null, uniqueName, false, false);
        }
    }

    @Test
    public void testGetUniqueFieldName() {
        // Verify that the accessor returns the name that was injected.
        String expected = "myUniqueField";
        Accessor accessor = new TestAccessor(expected);
        assertEquals("The unique field name should be returned unchanged", expected,
                accessor.getUniqueFieldName());

        // Verify that a null value is handled correctly (returns null).
        Accessor nullAccessor = new TestAccessor(null);
        assertNull("When the unique field name is null, getUniqueFieldName should return null",
                nullAccessor.getUniqueFieldName());
    }
}
