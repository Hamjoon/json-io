package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class WriteOptionsBuilder_addPermanentExcludedField_4_STest {

    // simple POJO used for the test
    public static class Sample {
        public String keep = "keepMe";
        public String discard = "removeMe";
    }

    @Test
    public void testAddPermanentExcludedField() {
        // Ensure the field is serialized before we add the permanent exclusion
        Sample before = new Sample();
        WriteOptions defaultOptions = WriteOptionsBuilder.with().build();
        String jsonBefore = JsonWriter.objectToJson(before, defaultOptions);
        assertThat(jsonBefore, containsString("keep"));
        assertThat(jsonBefore, containsString("discard"));

        // Add a permanent exclusion for the field "discard" on Sample.class
        WriteOptionsBuilder.addPermanentExcludedField(Sample.class, "discard");

        // Serialize again using a fresh options instance (the permanent exclusion is global)
        Sample after = new Sample();
        WriteOptions afterOptions = WriteOptionsBuilder.with().build();
        String jsonAfter = JsonWriter.objectToJson(after, afterOptions);

        // The kept field must still be present
        assertThat(jsonAfter, containsString("keep"));
        // The excluded field must NOT be present
        assertThat(jsonAfter, not(containsString("discard")));

        // Clean‑up: remove the permanent exclusion so other tests are not affected.
        // The WriteOptionsBuilder stores permanent exclusions in a private static map.
        // We clear it via reflection.
        try {
            java.lang.reflect.Field mapField = WriteOptionsBuilder.class.getDeclaredField("permanentExcludes");
            mapField.setAccessible(true);
            java.util.Map<?,?> map = (java.util.Map<?,?>) mapField.get(null);
            map.clear();
        } catch (Exception e) {
            // If reflection fails, we simply fail the test – the cleanup is important for test isolation.
            fail("Failed to clean up permanent exclusions: " + e);
        }
    }
}
