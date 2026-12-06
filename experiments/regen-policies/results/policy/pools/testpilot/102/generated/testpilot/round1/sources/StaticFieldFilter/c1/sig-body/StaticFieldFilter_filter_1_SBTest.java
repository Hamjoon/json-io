package com.cedarsoftware.io.reflect.filters.field;

import com.cedarsoftware.io.reflect.filters.field.StaticFieldFilter;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class StaticFieldFilter_filter_1_SBTest {

    @Test
    public void testFilter() throws Exception {
        // Arrange: create the filter and a class with static and instance fields
        StaticFieldFilter filter = new StaticFieldFilter();

        class Sample {
            static int staticInt;
            static final String STATIC_FINAL = "constant";
            int instanceInt;
        }

        // Act: obtain Field objects via reflection
        Field staticIntField = Sample.class.getDeclaredField("staticInt");
        Field staticFinalField = Sample.class.getDeclaredField("STATIC_FINAL");
        Field instanceIntField = Sample.class.getDeclaredField("instanceInt");

        // Assert: static fields are accepted, instance fields are rejected
        assertTrue("staticInt should be identified as static", filter.filter(staticIntField));
        assertTrue("STATIC_FINAL should be identified as static", filter.filter(staticFinalField));
        assertFalse("instanceInt should not be identified as static", filter.filter(instanceIntField));
    }
}
