package com.cedarsoftware.io.reflect.filters.method;

import com.cedarsoftware.io.reflect.filters.method.DefaultMethodFilter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link DefaultMethodFilter#filter(Class, String)}.
 */
public class DefaultMethodFilter_filter_1_STest {

    @Test
    public void testFilter() {
        DefaultMethodFilter filter = new DefaultMethodFilter();

        // Methods that are defined on java.lang.Object should be filtered out (return false)
        assertThat("Object.toString() should be filtered out", filter.filter(Object.class, "toString"), is(false));
        assertThat("Object.hashCode() should be filtered out", filter.filter(Object.class, "hashCode"), is(false));
        assertThat("Object.wait() should be filtered out", filter.filter(Object.class, "wait"), is(false));

        // A regular instance method that is not from java.lang.Object should be allowed (return true)
        assertThat("String.length() should be allowed", filter.filter(String.class, "length"), is(true));

        // A static method should also be allowed (the filter does not consider static vs instance)
        assertThat("Math.max() (static) should be allowed", filter.filter(Math.class, "max"), is(true));

        // A method that does not exist on the class should be filtered out (return false)
        assertThat("Non‑existent method should be filtered out", filter.filter(String.class, "nonExistentMethod"), is(false));
    }
}
