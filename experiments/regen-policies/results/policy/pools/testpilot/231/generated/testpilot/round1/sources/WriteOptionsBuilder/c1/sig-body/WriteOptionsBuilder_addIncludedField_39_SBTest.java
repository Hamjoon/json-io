package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.Map;
import java.util.Set;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_addIncludedField_39_SBTest {

    static class Sample {
        public int a;
        private String b;
    }

    @Test
    public void testAddIncludedField() throws Exception {
        // Arrange
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act
        builder.addIncludedField(Sample.class, "a");
        builder.addIncludedField(Sample.class, "b");

        // Use reflection to reach the private 'options' field inside the builder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // Inside the options object, retrieve the 'includedFieldNames' map
        Field incMapField = options.getClass().getDeclaredField("includedFieldNames");
        incMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Set<String>> incMap = (Map<Class<?>, Set<String>>) incMapField.get(options);

        // Assert that the map contains the Sample class as a key
        assertTrue("includedFieldNames should contain the Sample class", incMap.containsKey(Sample.class));

        // Assert that both field names were added to the set for Sample
        Set<String> fields = incMap.get(Sample.class);
        assertNotNull("Field set for Sample should not be null", fields);
        assertEquals("Exactly two fields should be recorded", 2, fields.size());
        assertTrue("Field set should contain 'a'", fields.contains("a"));
        assertTrue("Field set should contain 'b'", fields.contains("b"));
    }
}
