package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import java.util.Set;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addIncludedField_37_SDTest {

    @Test
    public void testAddIncludedField() {
        // Arrange: create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act: add an included field for a known class
        builder.addIncludedField(String.class, "value");

        // Build the WriteOptions instance to inspect the internal state
        WriteOptions options = builder.build();

        // Assert: the included‑fields set for String contains the entry we added
        Set<String> fields = options.getIncludedFields(String.class);
        assertNotNull("Field set for String class should not be null", fields);
        assertEquals("Exactly one field should be recorded for String class", 1, fields.size());
        assertTrue("Field set should contain the name \"value\"", fields.contains("value"));
    }
}
