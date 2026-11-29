package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.Map;
import java.util.Set;

public class WriteOptionsBuilder_addIncludedField_35_SBDTest {

    @Test
    public void testAddIncludedField() throws Exception {
        // Create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Add two fields for the same class
        builder.addIncludedField(String.class, "value");
        builder.addIncludedField(String.class, "length");

        // Use reflection to reach the private 'options' field inside the builder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // Inside the options object there is a map called 'includedFieldNames'
        Field mapField = options.getClass().getDeclaredField("includedFieldNames");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Set<String>> includedMap = (Map<Class<?>, Set<String>>) mapField.get(options);

        // Verify that the map contains exactly one entry for String.class
        assertEquals("Map should contain a single key", 1, includedMap.size());
        assertTrue("Map should contain String.class as key", includedMap.containsKey(String.class));

        // Verify that both field names are present in the set
        Set<String> fields = includedMap.get(String.class);
        assertNotNull("Field set should not be null", fields);
        assertEquals("Field set should contain two entries", 2, fields.size());
        assertTrue("Field set should contain 'value'", fields.contains("value"));
        assertTrue("Field set should contain 'length'", fields.contains("length"));

        // Verify that a null field name triggers an exception
        try {
            builder.addIncludedField(Integer.class, null);
            fail("Expected an exception when adding a null field name");
        } catch (Exception e) {
            // The exact exception type is implementation‑specific; we only require that it is a RuntimeException
            assertTrue("Exception should be a RuntimeException", e instanceof RuntimeException);
        }
    }
}
