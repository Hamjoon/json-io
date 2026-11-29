package com.cedarsoftware.io;

import org.junit.Test;

import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addPermanentNotImportedField_9_STest {

    // Simple class used for testing the permanent not‑imported field registration
    public static class Sample {
        public int ignoredField;
        public int anotherField;
    }

    @Test
    public void testAddPermanentNotImportedField() {
        // Arrange – create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act – add a permanent not‑imported field for Sample.class
        builder.addPermanentNotImportedField(Sample.class, "ignoredField");

        // Build the ReadOptions instance to expose the internal state via its public API
        ReadOptions options = builder.build();

        // Retrieve the map that stores the registrations
        Map<Class<?>, Set<String>> permanentMap = options.getPermanentNotImportedFields();

        // Assert – the map contains the class key
        assertTrue("Map should contain the Sample class as a key", permanentMap.containsKey(Sample.class));

        // Assert – the associated set contains the field name we added
        Set<String> fields = permanentMap.get(Sample.class);
        assertNotNull("Field set for Sample class should not be null", fields);
        assertTrue("Field set should contain 'ignoredField'", fields.contains("ignoredField"));
        assertEquals("Field set should contain exactly one entry", 1, fields.size());

        // Act – add the same field again and verify that the set does not grow
        builder.addPermanentNotImportedField(Sample.class, "ignoredField");
        // Re‑build to get the latest view
        options = builder.build();
        permanentMap = options.getPermanentNotImportedFields();
        Set<String> fieldsAfterDuplicate = permanentMap.get(Sample.class);
        assertSame("The field set instance should remain the same after duplicate addition", fields, fieldsAfterDuplicate);
        assertEquals("Duplicate addition must not increase the set size", 1, fieldsAfterDuplicate.size());

        // Act – add a second distinct field and verify both are present
        builder.addPermanentNotImportedField(Sample.class, "anotherField");
        options = builder.build();
        permanentMap = options.getPermanentNotImportedFields();
        Set<String> fieldsAfterSecond = permanentMap.get(Sample.class);
        assertEquals("Two distinct fields should now be present", 2, fieldsAfterSecond.size());
        assertTrue("Set should contain 'anotherField'", fieldsAfterSecond.contains("anotherField"));
        assertTrue("Set should still contain 'ignoredField'", fieldsAfterSecond.contains("ignoredField"));
    }
}
