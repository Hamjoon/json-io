package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.*;

public class WriteOptionsBuilder_addIncludedFields_38_SBTest {

    // Simple class used for testing field inclusion
    static class Sample {
        public int a;
        public String b;
        public double c;
    }

    @Test
    public void testAddIncludedFields() throws Exception {
        // Create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // First addition of fields
        builder.addIncludedFields(Sample.class, Arrays.asList("a", "b"));
        // Second addition, adding a new field and re‑adding an existing one
        builder.addIncludedFields(Sample.class, Collections.singleton("c"));

        // Use reflection to reach the private 'options' field inside the builder
        java.lang.reflect.Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // Inside the options object, retrieve the 'includedFieldNames' map
        java.lang.reflect.Field mapField = options.getClass().getDeclaredField("includedFieldNames");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Set<String>> includedMap = (Map<Class<?>, Set<String>>) mapField.get(options);

        // Verify the map contains an entry for Sample.class
        assertNotNull("includedFieldNames map should not be null", includedMap);
        assertTrue("Map should contain Sample.class as a key", includedMap.containsKey(Sample.class));

        // Verify the set of field names contains exactly the three distinct names added
        Set<String> fieldSet = includedMap.get(Sample.class);
        assertThat("Field set should contain a, b, c (any order)", fieldSet,
                Matchers.containsInAnyOrder("a", "b", "c"));
        assertEquals("Field set should have exactly 3 entries", 3, fieldSet.size());
    }
}
