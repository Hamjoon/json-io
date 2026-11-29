package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.Set;
import java.util.Arrays;

public class WriteOptionsBuilder_addIncludedField_37_SBTest {

    @Test
    public void testAddIncludedField() throws Exception {
        // Arrange
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act – add first field
        builder.addIncludedField(String.class, "value");

        // Use reflection to obtain the private 'options' field inside the builder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // Obtain the private 'includedFieldNames' map from the options instance
        Field incMapField = options.getClass().getDeclaredField("includedFieldNames");
        incMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Set<String>> incMap = (Map<Class<?>, Set<String>>) incMapField.get(options);

        // Assert that the map contains the expected entry
        assertNotNull("includedFieldNames map should not be null", incMap);
        assertTrue("Map should contain key String.class", incMap.containsKey(String.class));
        Set<String> fields = incMap.get(String.class);
        assertNotNull("Field set for String.class should not be null", fields);
        assertEquals("Field set should contain exactly one entry", 1, fields.size());
        assertTrue("Field set should contain 'value'", fields.contains("value"));

        // Act – add a second field for the same class
        builder.addIncludedField(String.class, "length");

        // Re‑read the map (the same instance is mutated)
        fields = incMap.get(String.class);
        assertEquals("Field set should now contain two entries", 2, fields.size());
        assertTrue("Field set should contain 'value'", fields.contains("value"));
        assertTrue("Field set should contain 'length'", fields.contains("length"));

        // Verify that adding a field for a different class creates a new entry
        builder.addIncludedField(Integer.class, "intValue");
        assertTrue("Map should now contain key Integer.class", incMap.containsKey(Integer.class));
        Set<String> intFields = incMap.get(Integer.class);
        assertNotNull("Field set for Integer.class should not be null", intFields);
        assertEquals("Field set for Integer.class should contain exactly one entry", 1, intFields.size());
        assertTrue("Field set should contain 'intValue'", intFields.contains("intValue"));

        // Verify that a null field name results in an exception
        try {
            builder.addIncludedField(Double.class, null);
            fail("Expected an exception when adding a null field name");
        } catch (Exception e) {
            // The library uses Convention.throwIfNull which throws IllegalArgumentException
            assertThat(e, Matchers.instanceOf(IllegalArgumentException.class));
        }
    }
}
