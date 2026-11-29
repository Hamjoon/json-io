package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

/**
 * Tests for {@link WriteOptionsBuilder#addExcludedField(Class, String)}.
 */
public class WriteOptionsBuilder_addExcludedField_38_STest {

    // Simple POJO used for the test
    public static class Sample {
        public String keep = "keep";
        public String exclude = "exclude";
    }

    @Test
    public void testAddExcludedField() {
        // Build WriteOptions with an excluded field
        WriteOptionsBuilder builder = new WriteOptionsBuilder()
                .addExcludedField(Sample.class, "exclude");
        WriteOptions options = builder.build();

        // Verify that the excluded field information is present in the options
        Map<Class<?>, Set<String>> excluded = options.getExcludedFields();
        assertNotNull("Excluded fields map should not be null", excluded);

        Set<String> sampleExcluded = excluded.get(Sample.class);
        assertNotNull("Excluded fields for Sample should not be null", sampleExcluded);
        assertTrue("Excluded set should contain 'exclude'", sampleExcluded.contains("exclude"));
        assertFalse("Excluded set should not contain 'keep'", sampleExcluded.contains("keep"));
    }
}
