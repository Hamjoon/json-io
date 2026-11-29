package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addExcludedField_40_SBTest {

    // simple class used for testing
    private static class SampleClass {
        public String visible;
        private String secret;
    }

    @Test
    public void testAddExcludedField() throws Exception {
        // arrange
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // act
        builder.addExcludedField(SampleClass.class, "secret");

        // use reflection to reach the private 'options' field inside the builder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // the WriteOptions class holds a map called 'excludedFieldNames'
        Field excludedMapField = options.getClass().getDeclaredField("excludedFieldNames");
        excludedMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Set<String>> excludedMap = (Map<Class<?>, Set<String>>) excludedMapField.get(options);

        // assert that the map contains the class key
        assertTrue("Map should contain the SampleClass key", excludedMap.containsKey(SampleClass.class));

        // assert that the set for SampleClass contains the excluded field name
        Set<String> excludedSet = excludedMap.get(SampleClass.class);
        assertNotNull("Excluded set should not be null", excludedSet);
        assertTrue("Excluded set should contain 'secret'", excludedSet.contains("secret"));

        // add another field for the same class and verify it is added to the same set
        builder.addExcludedField(SampleClass.class, "visible");
        // re‑read the map (the same reference is still valid)
        excludedSet = excludedMap.get(SampleClass.class);
        assertTrue("Excluded set should now also contain 'visible'", excludedSet.contains("visible"));
        assertEquals("Excluded set should contain exactly two entries", 2, excludedSet.size());
    }
}
