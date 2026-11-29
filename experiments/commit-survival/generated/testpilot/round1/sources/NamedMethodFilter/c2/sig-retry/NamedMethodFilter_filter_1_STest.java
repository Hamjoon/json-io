package com.cedarsoftware.io.reflect.filters.method;

import com.cedarsoftware.io.reflect.filters.MethodFilter;
import org.junit.Test;
import static org.junit.Assert.*;

public class NamedMethodFilter_filter_1_STest {

    @Test
    public void testFilter() {
        // Create a filter that excludes methods named "toString" for the Object class
        NamedMethodFilter filter = new NamedMethodFilter(Object.class, "toString");

        // The filter should return true (i.e., filter out) for the exact method name
        assertTrue("Expected method 'toString' to be filtered", filter.filter(Object.class, "toString"));

        // The filter should return false for any other method name
        assertFalse("Expected method 'hashCode' not to be filtered", filter.filter(Object.class, "hashCode"));
        assertFalse("Expected method 'equals' not to be filtered", filter.filter(Object.class, "equals"));
        assertFalse("Expected method '' (empty) not to be filtered", filter.filter(Object.class, ""));
        assertFalse("Expected null method name not to be filtered", filter.filter(Object.class, null));
    }
}
