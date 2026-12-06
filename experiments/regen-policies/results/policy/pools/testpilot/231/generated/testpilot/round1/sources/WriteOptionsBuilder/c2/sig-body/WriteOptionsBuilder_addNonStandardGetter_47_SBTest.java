package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addNonStandardGetter_47_SBTest {

    // Simple dummy class used for the test
    private static class Dummy {}

    @Test
    public void testAddNonStandardGetter() throws Exception {
        // Arrange
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        String fieldName = "myField";
        String methodName = "myGetter";

        // Act
        builder.addNonStandardGetter(Dummy.class, fieldName, methodName);

        // Use reflection to reach the private 'options' field inside WriteOptionsBuilder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // Inside the options object, retrieve the 'nonStandardGetters' map
        Field nsGettersField = options.getClass().getDeclaredField("nonStandardGetters");
        nsGettersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Map<String, String>> nonStandardGetters =
                (Map<Class<?>, Map<String, String>>) nsGettersField.get(options);

        // Assert that the map contains the expected entry
        assertNotNull("nonStandardGetters map should not be null", nonStandardGetters);
        assertTrue("Map should contain the Dummy class as a key", nonStandardGetters.containsKey(Dummy.class));

        Map<String, String> innerMap = nonStandardGetters.get(Dummy.class);
        assertNotNull("Inner map for Dummy class should not be null", innerMap);
        assertEquals("Inner map should contain exactly one entry", 1, innerMap.size());
        assertEquals("Getter method name should be stored correctly", methodName, innerMap.get(fieldName));
    }
}
