package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;

public class WriteOptionsBuilder_addNonStandardGetter_47_SBTest {

    // Simple class used as a key for the non‑standard getter map
    private static class Sample {}

    @Test
    public void testAddNonStandardGetter() throws Exception {
        // Arrange
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        Class<?> targetClass = Sample.class;
        String fieldName = "myField";
        String methodName = "myGetter";

        // Act
        WriteOptionsBuilder returned = builder.addNonStandardGetter(targetClass, fieldName, methodName);

        // Assert that the builder returns itself (fluent API)
        assertSame("addNonStandardGetter should return the same builder instance", builder, returned);

        // Use reflection to reach the private 'options' field inside the builder
        java.lang.reflect.Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // Inside the options object, retrieve the 'nonStandardGetters' map
        java.lang.reflect.Field gettersField = options.getClass().getDeclaredField("nonStandardGetters");
        gettersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Map<String, String>> nonStandardGetters =
                (Map<Class<?>, Map<String, String>>) gettersField.get(options);

        // Verify that the map now contains the expected entry
        assertTrue("Map should contain the target class as a key", nonStandardGetters.containsKey(targetClass));
        Map<String, String> innerMap = nonStandardGetters.get(targetClass);
        assertNotNull("Inner map for the class should not be null", innerMap);
        assertEquals("Method name should be stored for the given field", methodName, innerMap.get(fieldName));
    }
}
