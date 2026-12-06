package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.*;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addExcludedFields_42_SBTest {

    // simple POJO used for the test
    private static class Sample {
        public int a;
        public int b;
        public int c;
    }

    @Test
    public void testAddExcludedFields() throws Exception {
        // first map – two fields to exclude for Sample
        Map<Class<?>, Collection<String>> first = new HashMap<>();
        first.put(Sample.class, Arrays.asList("a", "b"));

        // second map – one more field for the same class
        Map<Class<?>, Collection<String>> second = new HashMap<>();
        second.put(Sample.class, Collections.singleton("c"));

        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // add the first map
        builder.addExcludedFields(first);
        // add the second map – should merge with the first
        builder.addExcludedFields(second);

        // -----------------------------------------------------------------
        // The WriteOptionsBuilder stores the excluded fields in a private map.
        // The exact field name is not part of the public API, so we obtain it
        // via reflection.  The implementation uses either "excludedFields" or
        // "excludedFieldNames".  We try both names.
        // -----------------------------------------------------------------
        Field mapField;
        try {
            mapField = WriteOptionsBuilder.class.getDeclaredField("excludedFields");
        } catch (NoSuchFieldException e) {
            mapField = WriteOptionsBuilder.class.getDeclaredField("excludedFieldNames");
        }
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Collection<String>> internalMap = (Map<Class<?>, Collection<String>>) mapField.get(builder);

        // Verify that the internal map contains the Sample class entry
        assertTrue("Internal map should contain Sample class", internalMap.containsKey(Sample.class));

        // Verify that the collection contains all three field names
        Collection<String> excluded = internalMap.get(Sample.class);
        assertNotNull("Excluded collection must not be null", excluded);
        assertEquals("Excluded collection should contain exactly three entries", 3, excluded.size());
        assertTrue("Excluded collection should contain 'a'", excluded.contains("a"));
        assertTrue("Excluded collection should contain 'b'", excluded.contains("b"));
        assertTrue("Excluded collection should contain 'c'", excluded.contains("c"));

        // Verify that the builder made a defensive copy (the stored collection is not the same instance as the input)
        assertNotSame("Builder should copy the collection, not keep the original reference",
                first.get(Sample.class), excluded);
        assertNotSame("Builder should copy the collection, not keep the original reference",
                second.get(Sample.class), excluded);
    }
}
