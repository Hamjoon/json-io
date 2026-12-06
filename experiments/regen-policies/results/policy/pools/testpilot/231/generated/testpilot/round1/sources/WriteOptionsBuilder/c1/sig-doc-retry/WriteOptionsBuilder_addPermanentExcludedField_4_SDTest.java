package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentExcludedField_4_SDTest {

    // simple POJO used for the test
    public static class Sample {
        public String foo = "fooValue";
        public int bar = 123;
    }

    @Test
    public void testAddPermanentExcludedField() throws Exception {
        // -----------------------------------------------------------------
        // 1. Verify that the permanent excluded field map does NOT contain the entry yet.
        // -----------------------------------------------------------------
        // The WriteOptionsBuilder keeps a static map of permanent excluded fields.
        // The exact field name is "permanentExcludedFields" (private static).
        Field mapField = WriteOptionsBuilder.class.getDeclaredField("permanentExcludedFields");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Set<String>> permanentMap = (Map<Class<?>, Set<String>>) mapField.get(null);

        // Ensure a clean state for the test class
        if (permanentMap.containsKey(Sample.class)) {
            permanentMap.get(Sample.class).clear();
            permanentMap.remove(Sample.class);
        }
        assertFalse("Map should not contain Sample before adding", permanentMap.containsKey(Sample.class));

        // -----------------------------------------------------------------
        // 2. Call the method under test.
        // -----------------------------------------------------------------
        WriteOptionsBuilder.addPermanentExcludedField(Sample.class, "foo");

        // -----------------------------------------------------------------
        // 3. Verify that the map now contains the class and field name.
        // -----------------------------------------------------------------
        assertTrue("Map should now contain Sample after adding", permanentMap.containsKey(Sample.class));
        Set<String> fields = permanentMap.get(Sample.class);
        assertNotNull("Field set for Sample should not be null", fields);
        assertTrue("Field set should contain 'foo'", fields.contains("foo"));

        // -----------------------------------------------------------------
        // 4. Verify that a newly serialized Sample respects the permanent exclusion.
        // -----------------------------------------------------------------
        Sample sample = new Sample();
        String json = JsonWriter.objectToJson(sample);   // uses default WriteOptions (which include permanent exclusions)

        // The excluded field must not appear in the JSON output.
        assertFalse("Serialized JSON should not contain excluded field 'foo'", json.contains("\"foo\""));
        // The non‑excluded field must appear.
        assertTrue("Serialized JSON should contain non‑excluded field 'bar'", json.contains("\"bar\""));
    }
}
