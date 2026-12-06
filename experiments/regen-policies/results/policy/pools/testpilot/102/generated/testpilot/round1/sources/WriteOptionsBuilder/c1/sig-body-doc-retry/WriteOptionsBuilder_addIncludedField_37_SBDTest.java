package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import org.hamcrest.Matchers;               // <-- added import
import java.lang.reflect.Field;
import java.util.Map;
import java.util.Set;
import java.util.Arrays;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_addIncludedField_37_SBDTest {

    // Simple class used for testing – the actual fields do not need to exist for the builder logic.
    private static class Sample {
        public int a;
        public int b;
    }

    @Test
    public void testAddIncludedField() throws Exception {
        // Arrange
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act – add two fields for the same class
        builder.addIncludedField(Sample.class, "a");
        builder.addIncludedField(Sample.class, "b");

        // Use reflection to reach the private 'options' field inside the builder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // Inside the options object, retrieve the 'includedFieldNames' map
        Field mapField = options.getClass().getDeclaredField("includedFieldNames");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Set<String>> includedMap = (Map<Class<?>, Set<String>>) mapField.get(options);

        // Assert that the map contains the Sample class as a key
        assertTrue("Map should contain the Sample class", includedMap.containsKey(Sample.class));

        // Assert that the set for Sample contains both field names we added
        Set<String> fields = includedMap.get(Sample.class);
        assertNotNull("Field set for Sample should not be null", fields);
        assertThat("Field set should contain both 'a' and 'b'",
                fields, Matchers.containsInAnyOrder("a", "b"));
    }
}
