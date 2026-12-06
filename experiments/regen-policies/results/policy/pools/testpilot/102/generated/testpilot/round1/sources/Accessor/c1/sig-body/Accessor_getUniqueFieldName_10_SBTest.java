package com.cedarsoftware.io.reflect;

import org.junit.Test;
import static org.junit.Assert.*;

public class Accessor_getUniqueFieldName_10_SBTest {

    /**
     * Simple concrete subclass of Accessor that allows us to inject a
     * value for the {@code uniqueFieldName} field via reflection.
     */
    private static class TestAccessor extends Accessor {
        TestAccessor(String uniqueName) {
            try {
                java.lang.reflect.Field f = Accessor.class.getDeclaredField("uniqueFieldName");
                f.setAccessible(true);
                f.set(this, uniqueName);
            } catch (Exception e) {
                throw new RuntimeException("Unable to set uniqueFieldName", e);
            }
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
