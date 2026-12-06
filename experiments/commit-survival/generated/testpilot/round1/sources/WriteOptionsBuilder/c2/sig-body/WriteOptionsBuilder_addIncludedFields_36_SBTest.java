package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.Collections;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addIncludedFields_36_SBTest {

    @Test
    public void testAddIncludedFields() throws Exception {
        // Arrange – create a builder and a sample class whose fields we will include
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        class Sample {
            public int x;
            public String y;
            public double z;
        }

        // Act – add a collection of field names, then add another to verify merging
        builder.addIncludedFields(Sample.class, Arrays.asList("x", "y"));
        builder.addIncludedFields(Sample.class, Collections.singletonList("z"));

        // Use reflection to reach the private 'options' field inside the builder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // Inside the options object, retrieve the private map 'includedFieldNames'
        Field mapField = options.getClass().getDeclaredField("includedFieldNames");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Set<String>> includedMap = (Map<Class<?>, Set<String>>) mapField.get(options);

        // Assert – the map contains an entry for Sample with all three field names
        Set<String> fields = includedMap.get(Sample.class);
        assertNotNull("The set of included fields for Sample should not be null", fields);
        assertEquals("The set should contain exactly three field names", 3, fields.size());
        assertTrue("The set should contain field 'x'", fields.contains("x"));
        assertTrue("The set should contain field 'y'", fields.contains("y"));
        assertTrue("The set should contain field 'z'", fields.contains("z"));
    }
}
