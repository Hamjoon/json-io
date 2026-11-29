package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addExcludedField_38_SBDTest {

    // Simple classes used for testing – they do not need any members.
    private static class SampleClass { }
    private static class AnotherClass { }

    @Test
    public void testAddExcludedField() throws Exception {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // first exclusion
        builder.addExcludedField(SampleClass.class, "firstField");

        // second exclusion for the same class
        builder.addExcludedField(SampleClass.class, "secondField");

        // exclusion for a different class
        builder.addExcludedField(AnotherClass.class, "onlyField");

        // -----------------------------------------------------------------
        // Use reflection to reach the private 'options' field and then the
        // 'excludedFieldNames' map inside it.
        // -----------------------------------------------------------------
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        Field mapField = options.getClass().getDeclaredField("excludedFieldNames");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Set<String>> excludedMap = (Map<Class<?>, Set<String>>) mapField.get(options);

        // Verify that the map contains the expected keys
        assertTrue("Map should contain SampleClass key", excludedMap.containsKey(SampleClass.class));
        assertTrue("Map should contain AnotherClass key", excludedMap.containsKey(AnotherClass.class));

        // Verify the set for SampleClass
        Set<String> sampleSet = excludedMap.get(SampleClass.class);
        assertEquals("SampleClass should have exactly 2 excluded fields", 2, sampleSet.size());
        assertTrue(sampleSet.containsAll(Arrays.asList("firstField", "secondField")));

        // Verify the set for AnotherClass
        Set<String> anotherSet = excludedMap.get(AnotherClass.class);
        assertEquals("AnotherClass should have exactly 1 excluded field", 1, anotherSet.size());
        assertTrue(anotherSet.contains("onlyField"));
    }
}
