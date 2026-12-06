package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.Map;

/**
 * Tests for {@link WriteOptionsBuilder#addNonStandardGetter(Class, String, String)}.
 */
public class WriteOptionsBuilder_addNonStandardGetter_45_SBDTest {

    // Simple class used for the test – it does not need any real implementation.
    private static class Sample {
        public int getFoo() { return 42; }
    }

    @Test
    public void testAddNonStandardGetter() throws Exception {
        // Arrange
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act
        builder.addNonStandardGetter(Sample.class, "foo", "getFoo");

        // Use reflection to obtain the private 'options' field inside the builder.
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // The 'options' object should have a private field named 'nonStandardGetters'.
        Field nonStdField = options.getClass().getDeclaredField("nonStandardGetters");
        nonStdField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Map<String, String>> nonStandardGetters =
                (Map<Class<?>, Map<String, String>>) nonStdField.get(options);

        // Assert that the map contains the expected entry.
        assertNotNull("nonStandardGetters map should not be null", nonStandardGetters);
        assertTrue("Map should contain the Sample class as a key",
                nonStandardGetters.containsKey(Sample.class));

        Map<String, String> innerMap = nonStandardGetters.get(Sample.class);
        assertNotNull("Inner map for Sample class should not be null", innerMap);
        assertEquals("Inner map should contain exactly one entry", 1, innerMap.size());
        assertEquals("Method name should be stored correctly", "getFoo", innerMap.get("foo"));
    }
}
