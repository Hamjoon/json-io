package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addExcludedField_40_SDTest {

    /** Simple POJO used for the test. */
    static class Sample {
        public String keep;
        public String excludeMe;
    }

    @Test
    public void testAddExcludedField() {
        // Arrange – create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act – add a single excluded field for Sample.class
        builder.addExcludedField(Sample.class, "excludeMe");

        // Build the WriteOptions instance that holds the configuration
        WriteOptions options = builder.build();

        // Assert – the excluded‑fields map contains the expected entry
        Map<Class<?>, Set<String>> excluded = options.getExcludedFields();
        assertNotNull("Excluded fields map should not be null", excluded);
        assertTrue("Map should contain Sample.class as a key", excluded.containsKey(Sample.class));

        Set<String> fields = excluded.get(Sample.class);
        assertNotNull("Field set for Sample.class should not be null", fields);
        assertEquals("Exactly one field should be excluded", 1, fields.size());
        assertTrue("The excluded field name should be 'excludeMe'", fields.contains("excludeMe"));
    }
}
