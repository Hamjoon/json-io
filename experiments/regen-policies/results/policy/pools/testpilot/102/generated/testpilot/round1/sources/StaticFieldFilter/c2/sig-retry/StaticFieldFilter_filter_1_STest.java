package com.cedarsoftware.io.reflect.filters.field;

import com.cedarsoftware.io.reflect.filters.field.StaticFieldFilter;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link StaticFieldFilter#filter(java.lang.reflect.Field)}.
 */
public class StaticFieldFilter_filter_1_STest {

    // Helper class containing both a static and an instance field.
    private static class Sample {
        static int staticField = 42;
        int instanceField = 7;
    }

    @Test
    public void testFilter() throws Exception {
        // Obtain Field objects via reflection.
        Field staticFld = Sample.class.getDeclaredField("staticField");
        Field instanceFld = Sample.class.getDeclaredField("instanceField");

        // Create the filter under test.
        StaticFieldFilter filter = new StaticFieldFilter();

        // The filter returns true for static fields (they are filtered out) and false for instance fields.
        assertThat("Static fields should be filtered out", filter.filter(staticFld), is(true));
        assertThat("Instance fields should be accepted", filter.filter(instanceFld), is(false));
    }
}
