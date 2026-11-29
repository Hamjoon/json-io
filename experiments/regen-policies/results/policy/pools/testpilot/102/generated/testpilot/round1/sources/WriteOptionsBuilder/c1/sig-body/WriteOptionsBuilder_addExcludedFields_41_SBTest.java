package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addExcludedFields_41_SBTest {

    // simple class used only for the test – its fields are irrelevant, only the Class object matters
    private static class SampleClass {
        public String a;
        public int b;
    }

    @Test
    public void testAddExcludedFields() throws Exception {
        // arrange
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // act – add two field names to be excluded for SampleClass
        builder.addExcludedFields(SampleClass.class, Arrays.asList("a", "b"));

        // obtain the built WriteOptions instance
        Object writeOptions = builder.build();   // the concrete type is WriteOptions, but we keep it as Object

        // use reflection to read the private 'excludedFieldNames' map inside WriteOptions
        Field mapField = writeOptions.getClass().getDeclaredField("excludedFieldNames");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Set<String>> excludedMap = (Map<Class<?>, Set<String>>) mapField.get(writeOptions);

        // assert – the map must contain an entry for SampleClass with both field names
        assertNotNull("excludedFieldNames map should not be null", excludedMap);
        assertTrue("Map should contain the SampleClass key", excludedMap.containsKey(SampleClass.class));

        Set<String> excludedFields = excludedMap.get(SampleClass.class);
        assertNotNull("Excluded fields set for SampleClass should not be null", excludedFields);
        assertEquals("Exactly two fields should be excluded", 2, excludedFields.size());
        assertTrue("Field 'a' should be excluded", excludedFields.contains("a"));
        assertTrue("Field 'b' should be excluded", excludedFields.contains("b"));
    }
}
