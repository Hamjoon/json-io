package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.util.Map;

/**
 * Tests for {@link WriteOptionsBuilder#addNonStandardGetter(Class, String, String)}.
 */
public class WriteOptionsBuilder_addNonStandardGetter_45_SBTest {

    @Test
    public void testAddNonStandardGetter() throws Exception {
        // Arrange
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        Class<?> targetClass = Sample.class;
        String fieldName = "myField";
        String methodName = "getMyField";

        // Act
        builder.addNonStandardGetter(targetClass, fieldName, methodName);

        // Assert – use reflection to inspect the private state of the builder
        // 1. Get the private 'options' field from WriteOptionsBuilder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);
        assertNotNull("options should not be null after construction", options);

        // 2. From the options object, get the 'nonStandardGetters' map
        Field mapField = options.getClass().getDeclaredField("nonStandardGetters");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Map<String, String>> nonStandardGetters =
                (Map<Class<?>, Map<String, String>>) mapField.get(options);
        assertNotNull("nonStandardGetters map should be instantiated", nonStandardGetters);

        // 3. Verify that the map contains the expected entry
        assertTrue("Map should contain the target class as a key", nonStandardGetters.containsKey(targetClass));
        Map<String, String> innerMap = nonStandardGetters.get(targetClass);
        assertNotNull("Inner map for the class should not be null", innerMap);
        assertEquals("Method name should be stored for the given field", methodName, innerMap.get(fieldName));
    }

    // Simple POJO used only as a key in the test
    static class Sample {
        private String myField;

        public String getMyField() {
            return myField;
        }
    }
}
