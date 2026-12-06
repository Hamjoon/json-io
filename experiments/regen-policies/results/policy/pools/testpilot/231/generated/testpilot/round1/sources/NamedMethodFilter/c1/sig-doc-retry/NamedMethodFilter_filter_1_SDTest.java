package com.cedarsoftware.io.reflect.filters.method;

import com.cedarsoftware.io.reflect.filters.MethodFilter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link NamedMethodFilter#filter(Class<?>, String)}.
 * Verifies correct handling of matching names, non‑matching names,
 * and {@code null} arguments (which should safely return {@code false}).
 */
public class NamedMethodFilter_filter_1_SDTest {

    @Test
    public void testFilter() {
        // Create a filter that matches the method name "length" for the String class
        MethodFilter filter = new NamedMethodFilter(String.class, "length");

        // Positive case: method name matches
        boolean matches = filter.filter(String.class, "length");
        assertThat("Expected filter to match method name \"length\" on String.class", matches, Matchers.is(true));

        // Negative case: method name does not match
        boolean notMatches = filter.filter(String.class, "substring");
        assertThat("Expected filter NOT to match method name \"substring\" on String.class", notMatches, Matchers.is(false));

        // Null class argument should be handled safely and return false
        boolean nullClass = filter.filter(null, "length");
        assertThat("Expected filter to return false when class argument is null", nullClass, Matchers.is(false));

        // Null method name argument should be handled safely and return false
        boolean nullMethod = filter.filter(String.class, null);
        assertThat("Expected filter to return false when method name argument is null", nullMethod, Matchers.is(false));

        // Both arguments null should also return false
        boolean bothNull = filter.filter(null, null);
        assertThat("Expected filter to return false when both arguments are null", bothNull, Matchers.is(false));
    }
}
