package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addExcludedField_40_SBDTest {

    // Simple POJO used for the test
    public static class Sample {
        public String secret;
        public String visible;
    }

    @Test
    public void testAddExcludedField() throws Exception {
        // Arrange – create a builder and add an excluded field for Sample
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        builder.addExcludedField(Sample.class, "secret");

        // Act – build the WriteOptions instance
        WriteOptions options = builder.build();

        // Use reflection to obtain the internal map that stores excluded field names
        Field excludedMapField = options.getClass().getDeclaredField("excludedFieldNames");
        excludedMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Set<String>> excludedMap = (Map<Class<?>, Set<String>>) excludedMapField.get(options);

        // Assert – the map contains the Sample class and the correct field name
        assertNotNull("Excluded field map should not be null", excludedMap);
        assertTrue("Map should contain the Sample class as a key", excludedMap.containsKey(Sample.class));

        Set<String> fields = excludedMap.get(Sample.class);
        assertNotNull("Field set for Sample should not be null", fields);
        assertEquals("Exactly one excluded field should be recorded", 1, fields.size());
        assertTrue("The excluded field set should contain 'secret'", fields.contains("secret"));

        // Add a second excluded field for the same class and verify the set grows
        builder.addExcludedField(Sample.class, "visible");
        WriteOptions options2 = builder.build();

        Field excludedMapField2 = options2.getClass().getDeclaredField("excludedFieldNames");
        excludedMapField2.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Set<String>> excludedMap2 = (Map<Class<?>, Set<String>>) excludedMapField2.get(options2);

        Set<String> fields2 = excludedMap2.get(Sample.class);
        assertNotNull("Field set for Sample after second addition should not be null", fields2);
        assertEquals("Two excluded fields should be recorded after second addition", 2, fields2.size());
        assertTrue("The excluded field set should contain 'secret'", fields2.contains("secret"));
        assertTrue("The excluded field set should contain 'visible'", fields2.contains("visible"));
    }
}
