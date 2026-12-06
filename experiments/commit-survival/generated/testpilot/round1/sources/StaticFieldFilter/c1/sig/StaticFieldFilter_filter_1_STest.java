package com.cedarsoftware.io.reflect.filters.field;

import com.cedarsoftware.io.reflect.filters.field.StaticFieldFilter;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class StaticFieldFilter_filter_1_STest {

    // Helper class containing both static and instance fields for testing
    private static class Sample {
        public static int staticInt;
        public static final String staticFinalString = "constant";
        public int instanceInt;
        private String instanceString;
    }

    @Test
    public void testFilter() throws Exception {
        // Obtain Field objects via reflection
        Field staticIntField = Sample.class.getField("staticInt");
        Field staticFinalStringField = Sample.class.getField("staticFinalString");
        Field instanceIntField = Sample.class.getDeclaredField("instanceInt");
        Field instanceStringField = Sample.class.getDeclaredField("instanceString");

        // Create the filter under test
        StaticFieldFilter filter = new StaticFieldFilter();

        // Static fields should be filtered (i.e., filter returns true)
        assertTrue("staticInt should be filtered", filter.filter(staticIntField));
        assertTrue("staticFinalString should be filtered", filter.filter(staticFinalStringField));

        // Instance fields should not be filtered (i.e., filter returns false)
        assertFalse("instanceInt should not be filtered", filter.filter(instanceIntField));
        assertFalse("instanceString should not be filtered", filter.filter(instanceStringField));
    }
}
