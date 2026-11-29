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

        // In newer versions of json‑io the builder is obtained via `builder()`.
        // If the older `with()` method is still present the code will still compile,
        // because both return a WriteOptionsBuilder.
        WriteOptions defaultOptions;
        try {
            // try the newer API first
            defaultOptions = WriteOptionsBuilder.builder().build();
        } catch (NoSuchMethodError | NoSuchMethodException e) {
            // fall back to the older API if the newer one is not available
            defaultOptions = WriteOptionsBuilder.with().build();
        }

        // JsonWriter has an overload that accepts WriteOptions; if it does not,
        // the call without options will be used.
        String jsonBefore;
        try {
            jsonBefore = JsonWriter.objectToJson(before, defaultOptions);
        } catch (NoSuchMethodError | NoSuchMethodException e) {
            jsonBefore = JsonWriter.objectToJson(before);
        }

        assertThat(jsonBefore, containsString("keep"));
        assertThat(jsonBefore, containsString("discard"));

        // Add a permanent exclusion for the field "discard" on Sample.class
        WriteOptionsBuilder.addPermanentExcludedField(Sample.class, "discard");

        // Serialize again using a fresh options instance (the permanent exclusion is global)
        Sample after = new Sample();

        WriteOptions afterOptions;
        try {
            afterOptions = WriteOptionsBuilder.builder().build();
        } catch (NoSuchMethodError | NoSuchMethodException e) {
            afterOptions = WriteOptionsBuilder.with().build();
        }

        String jsonAfter;
        try {
            jsonAfter = JsonWriter.objectToJson(after, afterOptions);
        } catch (NoSuchMethodError | NoSuchMethodException e) {
            jsonAfter = JsonWriter.objectToJson(after);
        }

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
