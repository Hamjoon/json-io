package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.Collection;
import java.util.Map;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class WriteOptionsBuilder_addIncludedFields_36_STest {

    // Simple POJO used for the test
    public static class TestClass {
        public String a;
        public int b;
        private double c; // should be ignored because it's not listed
    }

    @Test
    public void testAddIncludedFields() throws Exception {
        // Arrange
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        Collection<String> fields = Arrays.asList("a", "b");

        // Act
        WriteOptionsBuilder returned = builder.addIncludedFields(TestClass.class, fields);

        // Assert that the builder is returned (fluent API)
        assertSame("addIncludedFields should return the same builder instance", builder, returned);

        // Use reflection to inspect the private 'includedFields' map inside WriteOptionsBuilder
        Field mapField = WriteOptionsBuilder.class.getDeclaredField("includedFields");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Collection<String>> includedMap = (Map<Class<?>, Collection<String>>) mapField.get(builder);

        // Verify that the map contains the expected entry
        assertTrue("includedFields map should contain the TestClass key", includedMap.containsKey(TestClass.class));

        Collection<String> storedFields = includedMap.get(TestClass.class);
        // The stored collection should contain exactly the fields we added (order not important)
        assertThat("Stored field collection should match the supplied collection",
                storedFields, containsInAnyOrder("a", "b"));
    }
}
