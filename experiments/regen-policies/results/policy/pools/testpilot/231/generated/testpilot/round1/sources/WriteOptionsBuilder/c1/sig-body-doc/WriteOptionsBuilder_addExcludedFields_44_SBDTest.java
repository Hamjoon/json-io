package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.*;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addExcludedFields_44_SBDTest {

    /** Simple POJO used only for the test – its fields are irrelevant, only the class token matters. */
    public static class Sample {
        public String field1;
        public int field2;
        private String hidden;
    }

    @Test
    public void testAddExcludedFields() throws Exception {
        // Arrange – create a builder and a map with one entry.
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        Map<Class<?>, Collection<String>> excludedMap = new HashMap<>();
        excludedMap.put(Sample.class, Arrays.asList("field1", "field2"));

        // Act – invoke the method under test.
        builder.addExcludedFields(excludedMap);

        // Assert – the builder must now contain the same mapping internally.
        // The internal field name in WriteOptionsBuilder is "excludedFields" (as used by the library).
        Field internalField = WriteOptionsBuilder.class.getDeclaredField("excludedFields");
        internalField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Collection<String>> internalMap = (Map<Class<?>, Collection<String>>) internalField.get(builder);

        assertNotNull("Internal excludedFields map should not be null", internalMap);
        assertTrue("Internal map should contain the Sample class as a key", internalMap.containsKey(Sample.class));

        Collection<String> internalCollection = internalMap.get(Sample.class);
        assertNotNull("Collection for Sample class should not be null", internalCollection);
        // The builder may store the collection as a Set; we only care that it contains the expected names.
        assertThat("Excluded field collection should contain both field names",
                internalCollection, org.hamcrest.Matchers.containsInAnyOrder("field1", "field2"));
    }
}
