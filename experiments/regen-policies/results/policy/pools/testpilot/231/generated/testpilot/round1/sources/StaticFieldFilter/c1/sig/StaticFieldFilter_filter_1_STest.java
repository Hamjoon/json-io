package com.cedarsoftware.io.reflect.filters.field;

import com.cedarsoftware.io.reflect.filters.field.StaticFieldFilter;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class StaticFieldFilter_filter_1_STest {

    // Helper class containing both static and instance fields for testing
    private static class Sample {
        public static int staticField = 42;
        public int instanceField = 7;
    }

    @Test
    public void testFilter() throws NoSuchFieldException {
        // Obtain Field objects for the static and instance fields
        Field staticFld = Sample.class.getDeclaredField("staticField");
        Field instanceFld = Sample.class.getDeclaredField("instanceField");

        // Create the filter under test
        StaticFieldFilter filter = new StaticFieldFilter();

        // The filter should return true for static fields (i.e., filter them out)
        assertTrue("Static field should be filtered (return true)", filter.filter(staticFld));

        // The filter should return false for non‑static (instance) fields
        assertFalse("Instance field should not be filtered (return false)", filter.filter(instanceFld));
    }
}
