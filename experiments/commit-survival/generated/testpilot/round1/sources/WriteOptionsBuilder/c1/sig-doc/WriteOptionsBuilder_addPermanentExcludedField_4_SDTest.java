package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.reflect.filters.field.FieldFilter;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentExcludedField_4_SDTest {

    // Simple POJO used for the test
    public static class TestBean {
        public String included = "keep me";
        public String excluded = "drop me";
    }

    @Test
    public void testAddPermanentExcludedField() throws Exception {
        // Register a permanent excluded field for TestBean
        WriteOptionsBuilder.addPermanentExcludedField(TestBean.class, "excluded");

        // Build a fresh WriteOptions instance – it should contain the permanent exclusion
        WriteOptions options = WriteOptionsBuilder.newBuilder().build();

        // Obtain the field filter used by the options
        FieldFilter fieldFilter = options.getFieldFilter();
        assertNotNull("FieldFilter should not be null", fieldFilter);

        // Retrieve the two fields via reflection
        Field includedField = TestBean.class.getDeclaredField("included");
        Field excludedField = TestBean.class.getDeclaredField("excluded");

        // The filter must allow the included field
        assertTrue("Included field should be accepted by the filter",
                fieldFilter.include(includedField));

        // The filter must reject the excluded field
        assertFalse("Excluded field should be rejected by the filter",
                fieldFilter.include(excludedField));
    }
}
