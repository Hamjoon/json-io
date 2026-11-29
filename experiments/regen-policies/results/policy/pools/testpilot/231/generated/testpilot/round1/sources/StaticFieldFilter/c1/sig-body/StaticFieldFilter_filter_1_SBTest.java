package com.cedarsoftware.io.reflect.filters.field;

import com.cedarsoftware.io.reflect.filters.field.StaticFieldFilter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class StaticFieldFilter_filter_1_SBTest {

    // Helper class containing both static and instance fields
    private static class Sample {
        static int staticInt;
        static final String STATIC_FINAL = "CONST";
        int instanceInt;
        final String instanceFinal = "inst";
    }

    @Test
    public void testFilter() throws Exception {
        StaticFieldFilter filter = new StaticFieldFilter();

        Field staticField = Sample.class.getDeclaredField("staticInt");
        Field staticFinalField = Sample.class.getDeclaredField("STATIC_FINAL");
        Field instanceField = Sample.class.getDeclaredField("instanceInt");
        Field instanceFinalField = Sample.class.getDeclaredField("instanceFinal");

        // Static fields should be accepted (filter returns true)
        assertTrue("static field should be filtered as true", filter.filter(staticField));
        assertTrue("static final field should be filtered as true", filter.filter(staticFinalField));

        // Non‑static fields should be rejected (filter returns false)
        assertFalse("instance field should be filtered as false", filter.filter(instanceField));
        assertFalse("instance final field should be filtered as false", filter.filter(instanceFinalField));
    }
}
