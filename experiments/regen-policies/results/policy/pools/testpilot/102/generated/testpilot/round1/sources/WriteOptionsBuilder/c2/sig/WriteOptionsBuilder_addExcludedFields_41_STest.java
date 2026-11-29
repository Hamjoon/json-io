package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import java.util.*;
import java.lang.reflect.Field;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class WriteOptionsBuilder_addExcludedFields_41_STest {

    // Simple POJO used for the test
    public static class TestClass {
        public String field1;
        public int field2;
        private double field3;
    }

    @Test
    public void testAddExcludedFields() throws Exception {
        // Arrange
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        List<String> firstBatch = Arrays.asList("field1", "field2");
        List<String> secondBatch = Collections.singletonList("field3");

        // Act – first addition
        builder.addExcludedFields(TestClass.class, firstBatch);

        // Use reflection to obtain the internal map that stores excluded fields
        Field excludedMapField = WriteOptionsBuilder.class.getDeclaredField("excludedFields");
        excludedMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Collection<String>> excludedMap =
                (Map<Class<?>, Collection<String>>) excludedMapField.get(builder);

        // Assert – after first addition
        assertNotNull("Excluded fields map should not be null", excludedMap);
        assertTrue("Map should contain entry for TestClass", excludedMap.containsKey(TestClass.class));
        Collection<String> storedFields = excludedMap.get(TestClass.class);
        assertThat("Stored fields after first addition",
                storedFields, containsInAnyOrder("field1", "field2"));

        // Act – second addition (should merge with existing)
        builder.addExcludedFields(TestClass.class, secondBatch);

        // Re‑read the map (the same instance is used)
        storedFields = excludedMap.get(TestClass.class);
        assertThat("Stored fields after second addition (merged)",
                storedFields, containsInAnyOrder("field1", "field2", "field3"));
    }
}
