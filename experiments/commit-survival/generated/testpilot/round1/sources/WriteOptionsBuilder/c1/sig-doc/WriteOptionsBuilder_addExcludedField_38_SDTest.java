package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addExcludedField_38_SDTest {

    /** Simple POJO used for the test. */
    public static class Sample {
        public String visible = "yes";
        public String secret = "no";
    }

    @Test
    public void testAddExcludedField() {
        // Create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Add a single excluded field for Sample.class
        WriteOptionsBuilder returned = builder.addExcludedField(Sample.class, "secret");

        // Verify that the method returns the same builder (for chaining)
        assertSame("addExcludedField should return the same builder instance for chaining",
                builder, returned);

        // Build the WriteOptions instance
        WriteOptions options = builder.build();

        // Retrieve the map of excluded fields from the built options
        Map<Class<?>, Set<String>> excludedMap = options.getExcludedFields();

        // The map must contain an entry for Sample.class
        assertTrue("Excluded map should contain the Sample class", excludedMap.containsKey(Sample.class));

        // The set of excluded field names for Sample must contain exactly "secret"
        Set<String> excludedFields = excludedMap.get(Sample.class);
        assertNotNull("Excluded field set for Sample should not be null", excludedFields);
        assertEquals("There should be exactly one excluded field for Sample", 1, excludedFields.size());
        assertTrue("The excluded field set should contain 'secret'", excludedFields.contains("secret"));

        // Adding another field for the same class should augment the set, not replace it
        builder.addExcludedField(Sample.class, "visible");
        WriteOptions options2 = builder.build();
        Map<Class<?>, Set<String>> excludedMap2 = options2.getExcludedFields();
        Set<String> excludedFields2 = excludedMap2.get(Sample.class);
        assertEquals("After adding a second field, the set size should be 2", 2, excludedFields2.size());
        assertTrue("The set should now contain 'visible'", excludedFields2.contains("visible"));
        assertTrue("The set should still contain 'secret'", excludedFields2.contains("secret"));
    }
}
