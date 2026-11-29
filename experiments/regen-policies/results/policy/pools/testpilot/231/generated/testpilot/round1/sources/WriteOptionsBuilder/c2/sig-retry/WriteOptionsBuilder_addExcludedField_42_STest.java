package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addExcludedField_42_STest {

    // Simple test class used for the excluded‑field test
    private static class Dummy {
        public String visible;
        public String secret;
    }

    @Test
    public void testAddExcludedField() throws Exception {
        // Arrange – create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act – add an excluded field for Dummy.secret
        builder.addExcludedField(Dummy.class, "secret");

        // Build the immutable options object – the excluded‑field information lives there
        WriteOptions options = builder.build();

        // Use reflection to obtain the internal map that stores excluded fields.
        // In the current JSON‑IO source the field name in WriteOptions is "excludedFields".
        Field mapField = WriteOptions.class.getDeclaredField("excludedFields");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Set<String>> excludedMap =
                (Map<Class<?>, Set<String>>) mapField.get(options);

        // Assert – the map must contain the Dummy class as a key
        assertNotNull("Excluded fields map should not be null", excludedMap);
        assertTrue("Map should contain Dummy.class as a key", excludedMap.containsKey(Dummy.class));

        // The associated set must contain exactly the field name we added
        Set<String> fields = excludedMap.get(Dummy.class);
        assertNotNull("Field set for Dummy should not be null", fields);
        assertEquals("Exactly one excluded field should be present", 1, fields.size());
        assertTrue("The excluded field set should contain 'secret'", fields.contains("secret"));

        // Adding the same field again must not create duplicates
        builder.addExcludedField(Dummy.class, "secret");
        // Re‑build to get the updated view
        options = builder.build();
        excludedMap = (Map<Class<?>, Set<String>>) mapField.get(options);
        assertEquals("Adding the same field again must not increase the set size",
                1, excludedMap.get(Dummy.class).size());

        // Adding a second field for the same class should be reflected
        builder.addExcludedField(Dummy.class, "visible");
        options = builder.build();
        excludedMap = (Map<Class<?>, Set<String>>) mapField.get(options);
        Set<String> updatedFields = excludedMap.get(Dummy.class);
        assertEquals("Two distinct fields should now be excluded", 2, updatedFields.size());
        assertTrue("The set should contain 'visible'", updatedFields.contains("visible"));
        assertTrue("The set should still contain 'secret'", updatedFields.contains("secret"));
    }
}
