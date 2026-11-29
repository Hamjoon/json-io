package com.cedarsoftware.io.reflect.filters.method;

import com.cedarsoftware.io.reflect.filters.MethodFilter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class NamedMethodFilter_filter_1_STest {

    @Test
    public void testFilter() {
        // Arrange: create a filter that only accepts the method name "toString"
        // The NamedMethodFilter constructor requires a Class<?> argument; we use Object.class
        // because the filter implementation only checks the method name, not the class.
        MethodFilter filter = new NamedMethodFilter(Object.class, "toString");

        // Act & Assert: the filter should accept "toString" for any class
        assertThat("Filter should accept the exact method name",
                filter.filter(Object.class, "toString"), is(true));

        // Act & Assert: the filter should reject any other method name
        assertThat("Filter should reject a different method name",
                filter.filter(Object.class, "hashCode"), is(false));

        // Additional sanity check with a different class
        assertThat("Filter should still accept the correct name on another class",
                filter.filter(String.class, "toString"), is(true));
        assertThat("Filter should still reject an incorrect name on another class",
                filter.filter(String.class, "length"), is(false));
    }
}
