package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addPermanentNotImportedField_8_SDTest {

    @Test
    public void testAddPermanentNotImportedField() throws Exception {
        // Arrange – create a builder and add a permanent not‑imported field
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.addPermanentNotImportedField(String.class, "value");

        // Act – build the ReadOptions instance
        ReadOptions options = builder.build();

        // Use reflection to obtain the internal map that stores permanent not‑imported fields.
        // This avoids reliance on a public getter (which may not exist in all library versions).
        Field mapField = options.getClass().getDeclaredField("permanentNotImportedFields");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Set<String>> permanentMap = (Map<Class<?>, Set<String>>) mapField.get(options);

        // Assert – the map contains the expected entry
        assertNotNull("The permanent not‑imported fields map should not be null", permanentMap);
        assertTrue("The map should contain an entry for String.class", permanentMap.containsKey(String.class));

        Set<String> fields = permanentMap.get(String.class);
        assertNotNull("The set of fields for String.class should not be null", fields);
        assertEquals("Exactly one field should be registered for String.class", 1, fields.size());
        assertTrue("The field 'value' should be registered as permanent not‑imported", fields.contains("value"));
    }
}
