package com.cedarsoftware.io.reflect.filters.field;

import com.cedarsoftware.io.reflect.filters.field.StaticFieldFilter;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class StaticFieldFilter_filter_1_SBTest {

    // Helper class containing both static and instance fields for testing
    private static class Sample {
        public static int staticInt;
        public String instanceString;
        private static final double STATIC_FINAL_DOUBLE = 3.14;
        private long instanceLong;
    }

    @Test
    public void testFilter() throws Exception {
        StaticFieldFilter filter = new StaticFieldFilter();

        // Obtain fields via reflection
        Field staticIntField = Sample.class.getField("staticInt");
        Field instanceStringField = Sample.class.getField("instanceString");
        Field staticFinalDoubleField = Sample.class.getDeclaredField("STATIC_FINAL_DOUBLE");
        Field instanceLongField = Sample.class.getDeclaredField("instanceLong");

        // Verify that static fields are accepted (filter returns true)
        assertTrue("staticInt should be identified as static", filter.filter(staticIntField));
        assertTrue("STATIC_FINAL_DOUBLE should be identified as static", filter.filter(staticFinalDoubleField));

        // Verify that instance fields are rejected (filter returns false)
        assertFalse("instanceString should be identified as non‑static", filter.filter(instanceStringField));
        assertFalse("instanceLong should be identified as non‑static", filter.filter(instanceLongField));
    }
}
