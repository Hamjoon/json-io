package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Map;
import java.util.Set;

/**
 * Tests for {@link ReadOptionsBuilder#addPermanentNotImportedField(Class, String)}.
 */
public class ReadOptionsBuilder_addPermanentNotImportedField_8_STest {

    /** Simple class used only for testing field registration. */
    private static class Dummy {
        public String ignoredField;
    }

    @Test
    public void testAddPermanentNotImportedField() {
        // Arrange: create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: register a permanent not‑imported field for Dummy
        builder.addPermanentNotImportedField(Dummy.class, "ignoredField");

        // Build the immutable options object
        ReadOptions options = builder.build();

        // Assert: the builder (and therefore the options) contain the registration
        // The ReadOptions class does not expose the map directly, but the builder does.
        Map<Class<?>, Set<String>> map = builder.getPermanentNotImportedFields();

        assertNotNull("Permanent not‑imported fields map should not be null", map);
        assertTrue("Map should contain entry for Dummy class", map.containsKey(Dummy.class));

        Set<String> fields = map.get(Dummy.class);
        assertNotNull("Field set for Dummy should not be null", fields);
        assertEquals("Exactly one field should be registered", 1, fields.size());
        assertThat("Field set should contain the registered name", fields, Matchers.hasItem("ignoredField"));
    }
}
