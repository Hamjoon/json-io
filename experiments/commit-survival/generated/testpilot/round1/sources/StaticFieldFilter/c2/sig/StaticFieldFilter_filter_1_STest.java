package com.cedarsoftware.io.reflect.filters.field;

import com.cedarsoftware.io.reflect.filters.field.StaticFieldFilter;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class StaticFieldFilter_filter_1_STest {

    @Test
    public void testFilter() throws NoSuchFieldException {
        // A simple class with one static and one instance field.
        class Sample {
            public static int staticField;
            public int instanceField;
        }

        // Obtain the Field objects via reflection.
        Field staticFld = Sample.class.getDeclaredField("staticField");
        Field instanceFld = Sample.class.getDeclaredField("instanceField");

        // Create the filter under test.
        StaticFieldFilter filter = new StaticFieldFilter();

        // Static fields should be filtered out (filter returns false).
        assertFalse("Static field should be filtered out", filter.filter(staticFld));

        // Non‑static (instance) fields should pass the filter (filter returns true).
        assertTrue("Instance field should not be filtered out", filter.filter(instanceFld));
    }
}
