package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.Map;

/**
 * Tests the {@code addNonStandardGetter} method of {@link WriteOptionsBuilder}.
 * The test verifies that the internal {@code nonStandardGetters} map is populated
 * correctly after invoking the method.
 */
public class WriteOptionsBuilder_addNonStandardGetter_45_SBDTest {

    @Test
    public void testAddNonStandardGetter() throws Exception {
        // Arrange
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        Class<?> targetClass = String.class;
        String fieldName = "myField";
        String methodName = "myMethod";

        // Act
        builder.addNonStandardGetter(targetClass, fieldName, methodName);

        // Use reflection to obtain the private 'options' field inside WriteOptionsBuilder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);
        assertNotNull("Options object should not be null", options);

        // Inside the options object, obtain the private 'nonStandardGetters' map
        Field nonStandardGettersField = options.getClass().getDeclaredField("nonStandardGetters");
        nonStandardGettersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Map<String, String>> nonStandardGetters =
                (Map<Class<?>, Map<String, String>>) nonStandardGettersField.get(options);

        // Assert that the map contains the expected entry
        assertNotNull("nonStandardGetters map should not be null", nonStandardGetters);
        assertTrue("Map should contain the target class as a key", nonStandardGetters.containsKey(targetClass));

        Map<String, String> innerMap = nonStandardGetters.get(targetClass);
        assertNotNull("Inner map for the target class should not be null", innerMap);
        assertEquals("Method name should be stored correctly for the field",
                methodName, innerMap.get(fieldName));
    }
}
