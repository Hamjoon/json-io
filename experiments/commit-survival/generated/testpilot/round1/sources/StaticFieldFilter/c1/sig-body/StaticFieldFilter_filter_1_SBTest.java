package com.cedarsoftware.io.reflect.filters.field;

import com.cedarsoftware.io.reflect.filters.field.StaticFieldFilter;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class StaticFieldFilter_filter_1_SBTest {

    // Helper class containing both static and instance fields
    private static class Sample {
        public static int staticInt;
        public int instanceInt;
        private static String staticString;
        private String instanceString;
    }

    @Test
    public void testFilter() throws Exception {
        StaticFieldFilter filter = new StaticFieldFilter();

        // Static fields – should be accepted (filter returns true)
        Field staticIntField = Sample.class.getDeclaredField("staticInt");
        assertTrue("public static int should be filtered as static", filter.filter(staticIntField));

        Field staticStringField = Sample.class.getDeclaredField("staticString");
        assertTrue("private static String should be filtered as static", filter.filter(staticStringField));

        // Instance fields – should be rejected (filter returns false)
        Field instanceIntField = Sample.class.getDeclaredField("instanceInt");
        assertFalse("public int instance field should not be filtered as static", filter.filter(instanceIntField));

        Field instanceStringField = Sample.class.getDeclaredField("instanceString");
        assertFalse("private String instance field should not be filtered as static", filter.filter(instanceStringField));
    }
}
