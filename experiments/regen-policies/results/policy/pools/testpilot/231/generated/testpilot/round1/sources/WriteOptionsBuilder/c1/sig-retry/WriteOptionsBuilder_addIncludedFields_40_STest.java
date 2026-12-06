package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.Collection;
import java.util.Map;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class WriteOptionsBuilder_addIncludedFields_40_STest {

    // simple POJO used for the test
    public static class TestClass {
        public String name;
        public int age;
    }

    @Test
    public void testAddIncludedFields() throws Exception {
        // arrange
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        Collection<String> fields = Arrays.asList("name", "age");

        // act
        builder.addIncludedFields(TestClass.class, fields);
        // Build the WriteOptions instance – the internal map lives there, not in the builder
        WriteOptions options = builder.build();

        // use reflection to obtain the internal map that stores the included fields
        Field mapField = WriteOptions.class.getDeclaredField("includedFields");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Collection<String>> includedMap =
                (Map<Class<?>, Collection<String>>) mapField.get(options);

        // assert
        assertNotNull("The internal includedFields map should not be null", includedMap);
        assertThat("Map should contain exactly one entry", includedMap.entrySet(), hasSize(1));
        assertTrue("Map should contain the TestClass key", includedMap.containsKey(TestClass.class));

        Collection<String> storedFields = includedMap.get(TestClass.class);
        assertNotNull("Stored field collection should not be null", storedFields);
        // the builder may store a copy, so we compare contents, not identity
        assertThat("Stored fields should match the supplied collection (order independent)",
                storedFields, containsInAnyOrder("name", "age"));
    }
}
