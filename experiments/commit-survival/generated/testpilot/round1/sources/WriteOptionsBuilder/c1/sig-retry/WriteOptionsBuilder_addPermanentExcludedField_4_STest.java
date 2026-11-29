package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Map;
import java.util.Set;

/**
 * Tests for {@link WriteOptionsBuilder#addPermanentExcludedField(Class, String)}.
 */
public class WriteOptionsBuilder_addPermanentExcludedField_4_STest {

    /** Simple POJO used for testing. */
    public static class Sample {
        public String keep = "keep";
        public String secret = "secret";
    }

    @Test
    public void testAddPermanentExcludedField() throws Exception {
        // Arrange – ensure the static map is clean for this class
        // (the map is private; we obtain it via reflection)
        java.lang.reflect.Field mapField;
        try {
            mapField = WriteOptionsBuilder.class.getDeclaredField("PERMANENT_EXCLUDED_FIELDS");
        } catch (NoSuchFieldException e) {
            // fallback to a possible alternative name used in older versions
            mapField = WriteOptionsBuilder.class.getDeclaredField("permanentExcludedFields");
        }
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Set<String>> permanentMap = (Map<Class<?>, Set<String>>) mapField.get(null);
        // Remove any stale entry that could interfere with the test
        permanentMap.remove(Sample.class);

        // Act – add a permanent excluded field
        WriteOptionsBuilder.addPermanentExcludedField(Sample.class, "secret");

        // Assert – the internal map now contains the entry
        assertTrue("Permanent map should contain the Sample class",
                permanentMap.containsKey(Sample.class));
        assertTrue("Permanent map should contain the field name 'secret' for Sample",
                permanentMap.get(Sample.class).contains("secret"));

        // Build WriteOptions and serialize a Sample instance
        WriteOptions options = new WriteOptionsBuilder().build();
        Sample instance = new Sample();
        String json = JsonWriter.objectToJson(instance, options);

        // Verify that the excluded field is not present in the JSON output
        assertThat("JSON should contain the kept field", json, Matchers.containsString("keep"));
        assertThat("JSON should NOT contain the excluded field", json, Matchers.not(Matchers.containsString("secret")));

        // Clean‑up – remove the entry so other tests are not affected
        permanentMap.remove(Sample.class);
    }
}
