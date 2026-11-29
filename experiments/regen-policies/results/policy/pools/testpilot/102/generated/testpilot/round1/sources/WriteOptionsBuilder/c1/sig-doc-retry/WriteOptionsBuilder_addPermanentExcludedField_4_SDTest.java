package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;

import static org.hamcrest.CoreMatchers.*;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the permanent‑field exclusion feature of {@link WriteOptionsBuilder}.
 */
public class WriteOptionsBuilder_addPermanentExcludedField_4_SDTest {

    /** Simple POJO used for the test. */
    public static class Sample {
        public String secret;   // field that will be permanently excluded
        public String visible;  // field that should remain visible
    }

    @Test
    public void testAddPermanentExcludedField() throws Exception {
        // -----------------------------------------------------------------
        // Arrange – create a sample instance and verify both fields are
        // serialized when no permanent exclusion has been added.
        // -----------------------------------------------------------------
        Sample sample = new Sample();
        sample.secret = "top‑secret";
        sample.visible = "public";

        String jsonBefore = JsonWriter.objectToJson(sample, null);
        assertThat("Both fields must be present before exclusion", jsonBefore,
                allOf(containsString("\"secret\""), containsString("\"visible\"")));

        // -----------------------------------------------------------------
        // Act – add a permanent exclusion for Sample.secret
        // -----------------------------------------------------------------
        WriteOptionsBuilder.addPermanentExcludedField(Sample.class, "secret");

        // -----------------------------------------------------------------
        // Assert – a newly created JSON string must now omit the secret field
        // while still containing the visible field.
        // -----------------------------------------------------------------
        String jsonAfter = JsonWriter.objectToJson(sample, null);
        assertThat("The secret field must be excluded after registration", jsonAfter,
                not(containsString("\"secret\"")));
        assertThat("The visible field must still be present", jsonAfter,
                containsString("\"visible\""));
    }
}
