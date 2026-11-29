package com.cedarsoftware.io.reflect.filters.method;

import com.cedarsoftware.io.reflect.filters.MethodFilter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link NamedMethodFilter#filter(Class, String)}.
 */
public class NamedMethodFilter_filter_1_SBTest {

    // Simple classes used for testing
    private static class TargetClass {}
    private static class OtherClass {}

    @Test
    public void testFilter() {
        // Arrange: create a filter that matches TargetClass and method name "myMethod"
        NamedMethodFilter filter = new NamedMethodFilter(TargetClass.class, "myMethod");

        // Act & Assert: matching class and method name should return true
        assertTrue("Filter should accept matching class and method name",
                filter.filter(TargetClass.class, "myMethod"));

        // Act & Assert: same class but different method name should return false
        assertFalse("Filter should reject different method name",
                filter.filter(TargetClass.class, "otherMethod"));

        // Act & Assert: different class but same method name should return false
        assertFalse("Filter should reject different class",
                filter.filter(OtherClass.class, "myMethod"));

        // Act & Assert: completely unrelated class and method should also return false
        assertFalse("Filter should reject unrelated class and method",
                filter.filter(String.class, "toString"));
    }
}
