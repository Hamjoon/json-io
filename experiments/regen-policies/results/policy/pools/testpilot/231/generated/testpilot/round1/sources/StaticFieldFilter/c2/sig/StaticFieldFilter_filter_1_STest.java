package com.cedarsoftware.io.reflect.filters.field;

import com.cedarsoftware.io.reflect.filters.field.StaticFieldFilter;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class StaticFieldFilter_filter_1_STest {

    // Helper class containing various kinds of fields
    private static class TestClass {
        static int staticField;
        int instanceField;
        static final String STATIC_FINAL = "constant";
        final int instanceFinal = 42;
    }

    @Test
    public void testFilter() throws Exception {
        // Arrange
        StaticFieldFilter filter = new StaticFieldFilter();

        Field staticField = TestClass.class.getDeclaredField("staticField");
        Field instanceField = TestClass.class.getDeclaredField("instanceField");
        Field staticFinalField = TestClass.class.getDeclaredField("STATIC_FINAL");
        Field instanceFinalField = TestClass.class.getDeclaredField("instanceFinal");

        // Act & Assert
        assertTrue("static field should be accepted", filter.filter(staticField));
        assertTrue("static final field should be accepted", filter.filter(staticFinalField));
        assertFalse("instance field should be rejected", filter.filter(instanceField));
        assertFalse("instance final field should be rejected", filter.filter(instanceFinalField));
    }
}
