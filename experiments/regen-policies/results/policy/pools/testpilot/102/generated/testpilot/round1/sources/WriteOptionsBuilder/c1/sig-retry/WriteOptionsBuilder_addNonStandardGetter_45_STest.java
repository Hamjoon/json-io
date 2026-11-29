package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addNonStandardGetter_45_STest {

    // Simple class used for the test
    public static class TestClass {
        public String myGetter() { return "value"; }
    }

    @Test
    public void testAddNonStandardGetter() throws Exception {
        // Arrange – create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act – register a non‑standard getter
        builder.addNonStandardGetter(TestClass.class, "myField", "myGetter");

        // Build the WriteOptions instance – the registrations are stored there
        WriteOptions options = builder.build();

        // Use reflection to obtain the internal map that stores the registrations
        Field mapField = WriteOptions.class.getDeclaredField("nonStandardGetters");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Map<String, String>> nonStandardGetters =
                (Map<Class<?>, Map<String, String>>) mapField.get(options);

        // Assert – the outer map contains an entry for TestClass
        assertNotNull("nonStandardGetters map should not be null", nonStandardGetters);
        assertTrue("nonStandardGetters should contain TestClass key",
                nonStandardGetters.containsKey(TestClass.class));

        // Assert – the inner map contains the field‑to‑method mapping we added
        Map<String, String> innerMap = nonStandardGetters.get(TestClass.class);
        assertNotNull("Inner map for TestClass should not be null", innerMap);
        assertEquals("Inner map should contain exactly one entry", 1, innerMap.size());
        assertEquals("myGetter", innerMap.get("myField"));
    }
}
