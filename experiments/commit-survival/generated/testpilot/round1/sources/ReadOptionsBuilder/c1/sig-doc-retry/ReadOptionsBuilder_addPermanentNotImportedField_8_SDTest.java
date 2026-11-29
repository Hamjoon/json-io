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

        // -----------------------------------------------------------------
        // The internal map that stores permanent not‑imported fields lives in
        // the builder, not in the ReadOptions instance.  We therefore obtain
        // it from the builder via reflection.
        // -----------------------------------------------------------------
        Field mapField = builder.getClass().getDeclaredField("permanentNotImportedFields");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Set<String>> permanentMap =
                (Map<Class<?>, Set<String>>) mapField.get(builder);

        // Assert – the map contains the expected entry
        assertNotNull("The permanent not‑imported fields map should not be null", permanentMap);
        assertTrue("The map should contain an entry for String.class", permanentMap.containsKey(String.class));

        Set<String> fields = permanentMap.get(String.class);
        assertNotNull("The set of fields for String.class should not be null", fields);
        assertEquals("Exactly one field should be registered for String.class", 1, fields.size());
        assertTrue("The field 'value' should be registered as permanent not‑imported", fields.contains("value"));

        // Act – build the ReadOptions instance (just to ensure the builder still works)
        ReadOptions options = builder.build();
        assertNotNull("ReadOptions instance should be created", options);
    }
}
