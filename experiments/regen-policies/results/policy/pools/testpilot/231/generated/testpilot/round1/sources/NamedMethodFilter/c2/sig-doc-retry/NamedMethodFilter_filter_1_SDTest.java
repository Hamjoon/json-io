package com.cedarsoftware.io.reflect.filters.method;

import com.cedarsoftware.io.reflect.filters.MethodFilter;
import org.junit.Test;
import static org.junit.Assert.*;

public class NamedMethodFilter_filter_1_SDTest {

    // Simple dummy class used only to satisfy the Class<?> parameter.
    private static class Dummy {}

    @Test
    public void testFilter() {
        // Create a filter that matches the method name "targetMethod".
        // NamedMethodFilter requires the declaring class and the method name.
        MethodFilter filter = new NamedMethodFilter(Dummy.class, "targetMethod");

        // Positive case: exact name match should return true.
        assertTrue("Exact name match should be accepted",
                filter.filter(Dummy.class, "targetMethod"));

        // Negative case: different name should return false.
        assertFalse("Different name should be rejected",
                filter.filter(Dummy.class, "otherMethod"));

        // Null class argument should be safely handled and return false.
        assertFalse("Null class should be rejected",
                filter.filter(null, "targetMethod"));

        // Null method name argument should be safely handled and return false.
        assertFalse("Null method name should be rejected",
                filter.filter(Dummy.class, null));

        // Both arguments null should also return false.
        assertFalse("Both arguments null should be rejected",
                filter.filter(null, null));

        // Verify that the filter does not depend on the actual class content (using a different class).
        assertTrue("Same name with a different class should still be accepted",
                filter.filter(String.class, "targetMethod"));
    }
}
