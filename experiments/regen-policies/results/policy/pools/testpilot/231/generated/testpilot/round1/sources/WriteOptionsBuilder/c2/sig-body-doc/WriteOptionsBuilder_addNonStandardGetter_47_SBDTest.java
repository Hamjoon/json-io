package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addNonStandardGetter_47_SBDTest {

    @Test
    public void testAddNonStandardGetter() throws Exception {
        // Arrange
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        Class<?> targetClass = java.time.Instant.class;
        String fieldName = "epochSecond";
        String methodName = "getEpochSecond";

        // Act
        builder.addNonStandardGetter(targetClass, fieldName, methodName);

        // Use reflection to reach the private 'options' field inside WriteOptionsBuilder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // The 'options' object holds a private Map<Class<?>, Map<String,String>> called 'nonStandardGetters'
        Field nonStdGettersField = options.getClass().getDeclaredField("nonStandardGetters");
        nonStdGettersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Map<String, String>> nonStandardGetters =
                (Map<Class<?>, Map<String, String>>) nonStdGettersField.get(options);

        // Assert that the map contains the expected entry
        assertNotNull("nonStandardGetters map should not be null", nonStandardGetters);
        assertTrue("Map should contain the target class as a key", nonStandardGetters.containsKey(targetClass));

        Map<String, String> innerMap = nonStandardGetters.get(targetClass);
        assertNotNull("Inner map for the class should not be null", innerMap);
        assertEquals("Method name should be stored correctly for the field",
                methodName, innerMap.get(fieldName));
    }
}
