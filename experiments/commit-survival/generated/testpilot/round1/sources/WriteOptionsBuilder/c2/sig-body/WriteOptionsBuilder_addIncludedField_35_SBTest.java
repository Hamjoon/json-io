package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.Map;
import java.util.Set;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_addIncludedField_35_SBTest {

    // Simple test class used for the include‑field test
    private static class Sample {
        public String name;
        private int id;
    }

    @Test
    public void testAddIncludedField() throws Exception {
        // --------------------------------------------------------------------
        // 1. Verify that a normal call adds the field name to the internal map
        // --------------------------------------------------------------------
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        builder.addIncludedField(Sample.class, "name");

        // Access the private 'options' field inside WriteOptionsBuilder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // Access the private 'includedFieldNames' map inside the options object
        Field mapField = options.getClass().getDeclaredField("includedFieldNames");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Set<String>> includedMap = (Map<Class<?>, Set<String>>) mapField.get(options);

        // The map must contain the Sample class as a key
        assertTrue("Map should contain the Sample class", includedMap.containsKey(Sample.class));
        // The associated set must contain exactly the field we added
        Set<String> fields = includedMap.get(Sample.class);
        assertNotNull("Field set should not be null", fields);
        assertEquals("Field set should contain exactly one entry", 1, fields.size());
        assertTrue("Field set should contain 'name'", fields.contains("name"));

        // --------------------------------------------------------------------
        // 2. Verify that a null field name triggers the expected exception
        // --------------------------------------------------------------------
        try {
            builder.addIncludedField(Sample.class, null);
            fail("Expected an IllegalArgumentException when includedFieldName is null");
        } catch (Exception e) {
            // The library uses Convention.throwIfNull which throws IllegalArgumentException
            assertTrue("Exception should be IllegalArgumentException",
                    e instanceof IllegalArgumentException);
        }
    }
}
