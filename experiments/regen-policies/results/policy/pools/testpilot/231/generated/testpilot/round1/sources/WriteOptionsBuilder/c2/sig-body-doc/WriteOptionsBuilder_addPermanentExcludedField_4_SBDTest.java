package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentExcludedField_4_SBDTest {

    // Simple POJO used for the test
    public static class TestClass {
        public String secret = "shouldBeExcluded";
        public String visible = "shouldBePresent";
    }

    @Test
    public void testAddPermanentExcludedField() throws Exception {
        // Ensure the permanent exclusion is added
        WriteOptionsBuilder.addPermanentExcludedField(TestClass.class, "secret");

        // Build a fresh WriteOptions instance – it should honour the permanent exclusion
        WriteOptions options = WriteOptionsBuilder.builder().build();

        // Serialize an instance of TestClass
        String json = JsonWriter.objectToJson(new TestClass(), options);

        // The JSON must contain the visible field and must NOT contain the secret field
        assertTrue("JSON should contain the visible field", json.contains("\"visible\""));
        assertFalse("JSON should NOT contain the secret field", json.contains("secret"));

        // Clean up the static permanent exclusion map so other tests are not affected
        // (the map is private; we reach in via reflection)
        Field mapField = WriteOptionsBuilder.class.getDeclaredField("BASE_EXCLUDED_FIELD_NAMES");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Set<String>> map = (Map<Class<?>, Set<String>>) mapField.get(null);
        Set<String> set = map.get(TestClass.class);
        if (set != null) {
            set.remove("secret");
            if (set.isEmpty()) {
                map.remove(TestClass.class);
            }
        }
    }
}
