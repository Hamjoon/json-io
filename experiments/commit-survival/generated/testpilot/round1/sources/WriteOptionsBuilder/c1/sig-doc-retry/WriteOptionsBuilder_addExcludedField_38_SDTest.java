package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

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

        // Retrieve the set of excluded fields for Sample.class from the built options
        Set<String> excludedFields = options.getExcludedFields(Sample.class);
        assertNotNull("Excluded field set for Sample should not be null", excludedFields);
        assertEquals("There should be exactly one excluded field for Sample", 1, excludedFields.size());
        assertTrue("The excluded field set should contain 'secret'", excludedFields.contains("secret"));

        // Adding another field for the same class should augment the set, not replace it
        builder.addExcludedField(Sample.class, "visible");
        WriteOptions options2 = builder.build();

        Set<String> excludedFields2 = options2.getExcludedFields(Sample.class);
        assertNotNull("Excluded field set for Sample after second addition should not be null", excludedFields2);
        assertEquals("After adding a second field, the set size should be 2", 2, excludedFields2.size());
        assertTrue("The set should now contain 'visible'", excludedFields2.contains("visible"));
        assertTrue("The set should still contain 'secret'", excludedFields2.contains("secret"));
    }
}
