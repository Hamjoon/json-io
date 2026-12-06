package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addExcludedField_40_STest {

    // Simple POJO used for the test
    public static class Sample {
        public String secret;
        public String visible;
    }

    @Test
    public void testAddExcludedField() throws Exception {
        // Build options with an excluded field
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        builder.addExcludedField(Sample.class, "secret");
        WriteOptions options = builder.build();

        // Retrieve the field filter that the builder created
        FieldFilter filter = options.getFieldFilter();

        // Obtain the two fields via reflection
        Field secretField = Sample.class.getDeclaredField("secret");
        Field visibleField = Sample.class.getDeclaredField("visible");

        // The excluded field must be filtered out, the other must be included
        assertFalse("The 'secret' field should be excluded", filter.include(secretField));
        assertTrue("The 'visible' field should be included", filter.include(visibleField));
    }
}
