package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.Map;

public class ReadOptionsBuilder_coerceClass_46_SBTest {

    @Test
    public void testCoerceClass() throws Exception {
        // Arrange: create a builder and define source/destination classes
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        String sourceClassName = "java.lang.Integer";
        Class<?> destClass = String.class;

        // Act: invoke the method under test
        builder.coerceClass(sourceClassName, destClass);

        // Use reflection to obtain the internal ReadOptions instance
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // Use reflection to obtain the coercedTypes map from the ReadOptions instance
        Field coercedMapField = options.getClass().getDeclaredField("coercedTypes");
        coercedMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Class<?>> coercedMap = (Map<Class<?>, Class<?>>) coercedMapField.get(options);

        // Assert: the map should contain the mapping from Integer.class to String.class
        assertNotNull("Coerced types map should not be null", coercedMap);
        assertTrue("Coerced types map should contain the source class as a key",
                coercedMap.containsKey(Integer.class));
        assertEquals("Destination class should be mapped correctly",
                String.class, coercedMap.get(Integer.class));

        // Additional check: a non‑existent class name should not add any entry
        builder.coerceClass("non.existent.ClassName", Double.class);
        // The map size should remain unchanged
        assertEquals("Map size should remain unchanged after invalid class name",
                1, coercedMap.size());
    }
}
