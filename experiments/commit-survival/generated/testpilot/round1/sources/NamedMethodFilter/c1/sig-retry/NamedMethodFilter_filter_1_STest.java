package com.cedarsoftware.io.reflect.filters.method;

import com.cedarsoftware.io.reflect.filters.MethodFilter;
import org.junit.Test;
import static org.junit.Assert.*;

public class NamedMethodFilter_filter_1_STest {

    @Test
    public void testFilter() {
        // NamedMethodFilter should filter (i.e., return true) when the method name matches the configured name.
        // Here we configure it to filter the method named "getClass" on the String class.
        MethodFilter filter = new NamedMethodFilter(String.class, "getClass");

        // The filter should return true for the exact method name it was constructed with.
        assertTrue("Filter should match method name 'getClass'", filter.filter(String.class, "getClass"));

        // The filter should return false for any other method name.
        assertFalse("Filter should not match method name 'length'", filter.filter(String.class, "length"));
        assertFalse("Filter should not match method name 'toString'", filter.filter(Object.class, "toString"));
    }
}
