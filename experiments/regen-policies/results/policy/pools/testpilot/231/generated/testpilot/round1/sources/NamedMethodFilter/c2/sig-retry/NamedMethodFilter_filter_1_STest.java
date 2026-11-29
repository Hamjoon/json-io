package com.cedarsoftware.io.reflect.filters.method;

import com.cedarsoftware.io.reflect.filters.MethodFilter;
import org.junit.Test;
import static org.junit.Assert.*;

public class NamedMethodFilter_filter_1_STest {

    @Test
    public void testFilter() {
        // The filter should accept only the method name it was constructed with.
        NamedMethodFilter filter = new NamedMethodFilter(String.class, "length");

        // Positive case: method name matches the filter's name.
        assertTrue("Expected filter to accept method name 'length'", filter.filter(String.class, "length"));

        // Negative case: method name does not match the filter's name.
        assertFalse("Expected filter to reject method name 'substring'", filter.filter(String.class, "substring"));
    }
}
