package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.Map;
import java.util.Set;

/**
 * Tests for {@link WriteOptionsBuilder#addIncludedField(Class, String)}.
 */
public class WriteOptionsBuilder_addIncludedField_39_SBDTest {

    // Simple dummy class used for testing
    static class Dummy {
        public int a;
        public int b;
    }

    @Test
    public void testAddIncludedField() throws Exception {
        // Arrange
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act – add first field
        builder.addIncludedField(Dummy.class, "a");

        // Use reflection to obtain the internal map of included field names
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        Field mapField = options.getClass().getDeclaredField("includedFieldNames");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Set<String>> includedMap = (Map<Class<?>, Set<String>>) mapField.get(options);

        // Assert – first field is present
        assertTrue("Map should contain the Dummy class key", includedMap.containsKey(Dummy.class));
        assertTrue("Set for Dummy should contain field 'a'", includedMap.get(Dummy.class).contains("a"));

        // Act – add a second field for the same class
        builder.addIncludedField(Dummy.class, "b");

        // Assert – both fields are present and the set was not replaced
        Set<String> fields = includedMap.get(Dummy.class);
        assertThat("Set should contain both 'a' and 'b'",
                fields, Matchers.containsInAnyOrder("a", "b"));

        // Act & Assert – null field name should cause an exception
        try {
            builder.addIncludedField(Dummy.class, null);
            fail("Expected an exception when adding a null field name");
        } catch (Exception e) {
            // The implementation uses Convention.throwIfNull which throws IllegalArgumentException
            assertThat(e.getMessage(), Matchers.containsString("includedFieldName cannot be null"));
        }
    }
}
