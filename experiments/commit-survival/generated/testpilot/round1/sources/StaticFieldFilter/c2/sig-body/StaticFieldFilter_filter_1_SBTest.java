package com.cedarsoftware.io.reflect.filters.field;

import com.cedarsoftware.io.reflect.filters.field.StaticFieldFilter;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class StaticFieldFilter_filter_1_SBTest {

    // Helper class containing both static and instance fields for testing
    private static class Sample {
        public static int staticInt;
        private static String staticString;
        public double instanceDouble;
        private boolean instanceBoolean;
    }

    @Test
    public void testFilter() throws Exception {
        // Arrange
        StaticFieldFilter filter = new StaticFieldFilter();

        // Act & Assert
        Field staticIntField = Sample.class.getField("staticInt");
        assertTrue("staticInt should be identified as static", filter.filter(staticIntField));

        Field staticStringField = Sample.class.getDeclaredField("staticString");
        // make it accessible because it's private
        staticStringField.setAccessible(true);
        assertTrue("staticString should be identified as static", filter.filter(staticStringField));

        Field instanceDoubleField = Sample.class.getField("instanceDouble");
        assertFalse("instanceDouble should NOT be identified as static", filter.filter(instanceDoubleField));

        Field instanceBooleanField = Sample.class.getDeclaredField("instanceBoolean");
        instanceBooleanField.setAccessible(true);
        assertFalse("instanceBoolean should NOT be identified as static", filter.filter(instanceBooleanField));
    }
}
