package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.*;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addExcludedFields_43_SBDTest {

    // simple class used only for the test – its fields are irrelevant, only the Class object matters
    private static class SampleClass {
        public String a;
        public int b;
    }

    @Test
    public void testAddExcludedFields() throws Exception {
        // arrange
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // act – first addition
        List<String> firstFields = Arrays.asList("a", "b");
        builder.addExcludedFields(SampleClass.class, firstFields);

        // act – second addition (to verify merging behaviour)
        List<String> secondFields = Collections.singletonList("c");
        builder.addExcludedFields(SampleClass.class, secondFields);

        // use reflection to reach the internal map that stores excluded field names
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object optionsObj = optionsField.get(builder);

        // the WriteOptions class (inner or separate) holds a map called excludedFieldNames
        Field excludedMapField = optionsObj.getClass().getDeclaredField("excludedFieldNames");
        excludedMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Set<String>> excludedMap = (Map<Class<?>, Set<String>>) excludedMapField.get(optionsObj);

        // assert that the map contains an entry for SampleClass
        assertTrue("Map should contain SampleClass key", excludedMap.containsKey(SampleClass.class));

        // retrieve the set of excluded field names for SampleClass
        Set<String> excludedSet = excludedMap.get(SampleClass.class);

        // verify that all fields from both calls are present and that the set is a LinkedHashSet (preserves insertion order)
        List<String> expectedOrder = new ArrayList<>();
        expectedOrder.addAll(firstFields);
        expectedOrder.addAll(secondFields);
        assertEquals("Excluded set size should match total fields added", expectedOrder.size(), excludedSet.size());
        assertTrue("Excluded set should contain 'a'", excludedSet.contains("a"));
        assertTrue("Excluded set should contain 'b'", excludedSet.contains("b"));
        assertTrue("Excluded set should contain 'c'", excludedSet.contains("c"));

        // optional: verify insertion order is preserved (LinkedHashSet)
        if (excludedSet instanceof LinkedHashSet) {
            Iterator<String> it = excludedSet.iterator();
            for (String expected : expectedOrder) {
                assertEquals("Insertion order should be preserved", expected, it.next());
            }
        }
    }
}
