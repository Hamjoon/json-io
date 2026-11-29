package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addPermanentNotImportedField_8_STest {

    @Test
    public void testAddPermanentNotImportedField() {
        // Arrange: create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: add a permanent not‑imported field for a specific class
        builder.addPermanentNotImportedField(String.class, "value");
        // Add a second field for the same class to verify accumulation
        builder.addPermanentNotImportedField(String.class, "length");

        // Build the ReadOptions instance
        ReadOptions options = builder.build();

        // Assert: the internal map must contain the class key
        Map<Class<?>, Set<String>> map = options.getPermanentNotImportedFields();
        assertNotNull("Permanent not‑imported fields map should not be null", map);
        assertTrue("Map should contain entry for String.class", map.containsKey(String.class));

        // Assert: the set for String.class must contain both field names
        Set<String> fields = map.get(String.class);
        assertNotNull("Field set for String.class should not be null", fields);
        assertEquals("Exactly two fields should have been added", 2, fields.size());
        assertTrue("Field set should contain 'value'", fields.contains("value"));
        assertTrue("Field set should contain 'length'", fields.contains("length"));
    }
}
