package com.cedarsoftware.io.reflect.filters.field;

import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class StaticFieldFilter_filter_1_STest {

    // Helper class containing both static and instance fields for testing
    private static class Sample {
        static int staticInt = 42;
        int instanceInt = 7;
        static final String STATIC_FINAL = "CONST";
        final String instanceFinal = "final";
    }

    @Test
    public void testFilter() throws Exception {
        // Arrange: obtain Field objects for static and non‑static members
        Field staticIntField = Sample.class.getDeclaredField("staticInt");
        Field instanceIntField = Sample.class.getDeclaredField("instanceInt");
        Field staticFinalField = Sample.class.getDeclaredField("STATIC_FINAL");
        Field instanceFinalField = Sample.class.getDeclaredField("instanceFinal");

        FieldFilter filter = new StaticFieldFilter();

        // Act & Assert: static fields should be filtered out (filter returns false)
        assertFalse("Static field 'staticInt' should be filtered out", filter.filter(staticIntField));
        assertFalse("Static final field 'STATIC_FINAL' should be filtered out", filter.filter(staticFinalField));

        // Non‑static fields should pass the filter (filter returns true)
        assertTrue("Instance field 'instanceInt' should not be filtered out", filter.filter(instanceIntField));
        assertTrue("Instance final field 'instanceFinal' should not be filtered out", filter.filter(instanceFinalField));
    }
}
