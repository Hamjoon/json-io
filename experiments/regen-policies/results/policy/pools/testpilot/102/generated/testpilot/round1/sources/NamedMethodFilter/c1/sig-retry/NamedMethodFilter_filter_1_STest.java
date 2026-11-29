package com.cedarsoftware.io.reflect.filters.method;

import org.junit.Test;
import static org.junit.Assert.*;

public class NamedMethodFilter_filter_1_STest {

    @Test
    public void testFilter() {
        // Arrange: create a filter that accepts only the method name "targetMethod"
        // The constructor requires the target class and the method name to match.
        NamedMethodFilter filter = new NamedMethodFilter(String.class, "targetMethod");

        // Act & Assert: the filter should return true for the exact method name,
        // regardless of the class supplied (using String.class as a simple example)
        assertTrue("Filter should accept the exact method name",
                filter.filter(String.class, "targetMethod"));

        // Act & Assert: the filter should return false for any other method name
        assertFalse("Filter should reject a different method name",
                filter.filter(String.class, "otherMethod"));

        // Additional sanity check: null method name should be rejected (if the implementation guards against NPE)
        assertFalse("Filter should reject null method name",
                filter.filter(String.class, null));
    }
}
