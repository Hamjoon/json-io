package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.util.*;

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
    public void testAddExcludedFields() {
        // Arrange
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        List<String> firstBatch = Arrays.asList("field1", "field2");
        List<String> secondBatch = Collections.singletonList("field3");

        // Act – first addition
        builder.addExcludedFields(TestClass.class, firstBatch);

        // Retrieve the internal map via the public WriteOptions API
        WriteOptions optionsAfterFirst = builder.build();
        Map<Class<?>, Collection<String>> excludedMap = optionsAfterFirst.getExcludedFields();

        // Assert – after first addition
        assertNotNull("Excluded fields map should not be null", excludedMap);
        assertTrue("Map should contain entry for TestClass", excludedMap.containsKey(TestClass.class));
        Collection<String> storedFields = excludedMap.get(TestClass.class);
        assertThat("Stored fields after first addition",
                storedFields, containsInAnyOrder("field1", "field2"));

        // Act – second addition (should merge with existing)
        builder.addExcludedFields(TestClass.class, secondBatch);

        // Retrieve the map again (builder is mutable, so we need a fresh snapshot)
        WriteOptions optionsAfterSecond = builder.build();
        Map<Class<?>, Collection<String>> excludedMapAfterSecond = optionsAfterSecond.getExcludedFields();

        storedFields = excludedMapAfterSecond.get(TestClass.class);
        assertThat("Stored fields after second addition (merged)",
                storedFields, containsInAnyOrder("field1", "field2", "field3"));
    }
}
