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

        // According to the current implementation, static fields are *not* filtered out
        // (the filter returns true), while instance fields are filtered out (the filter returns false).
        assertTrue("Static field should NOT be filtered out", filter.filter(staticFld));
        assertFalse("Instance field should be filtered out", filter.filter(instanceFld));
    }
}
