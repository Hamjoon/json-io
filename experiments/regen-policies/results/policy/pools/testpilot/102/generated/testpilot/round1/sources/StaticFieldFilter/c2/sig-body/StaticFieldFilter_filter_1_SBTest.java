package com.cedarsoftware.io.reflect.filters.field;

import com.cedarsoftware.io.reflect.filters.field.StaticFieldFilter;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class StaticFieldFilter_filter_1_SBTest {

    // Helper class containing a mix of static and instance fields
    private static class Sample {
        public static int staticInt;
        public int instanceInt;
        private static String staticString;
        private String instanceString;
        protected static final double STATIC_FINAL = 3.14;
        protected final double instanceFinal = 2.71;
    }

    @Test
    public void testFilter() throws Exception {
        // Arrange
        StaticFieldFilter filter = new StaticFieldFilter();

        Field staticIntField = Sample.class.getDeclaredField("staticInt");
        Field instanceIntField = Sample.class.getDeclaredField("instanceInt");
        Field staticStringField = Sample.class.getDeclaredField("staticString");
        Field instanceStringField = Sample.class.getDeclaredField("instanceString");
        Field staticFinalField = Sample.class.getDeclaredField("STATIC_FINAL");
        Field instanceFinalField = Sample.class.getDeclaredField("instanceFinal");

        // Act & Assert
        assertTrue("staticInt should be identified as static", filter.filter(staticIntField));
        assertFalse("instanceInt should not be identified as static", filter.filter(instanceIntField));

        assertTrue("staticString should be identified as static", filter.filter(staticStringField));
        assertFalse("instanceString should not be identified as static", filter.filter(instanceStringField));

        assertTrue("STATIC_FINAL should be identified as static", filter.filter(staticFinalField));
        assertFalse("instanceFinal should not be identified as static", filter.filter(instanceFinalField));
    }
}
