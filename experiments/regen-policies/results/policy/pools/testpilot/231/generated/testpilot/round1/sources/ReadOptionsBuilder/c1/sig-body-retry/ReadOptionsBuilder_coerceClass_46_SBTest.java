package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_coerceClass_46_SBTest {

    @Test
    public void testCoerceClass() throws Exception {
        // Arrange: create a builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Use reflection to obtain the internal ReadOptions instance and its coercedTypes map
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        Field coercedMapField = options.getClass().getDeclaredField("coercedTypes");
        coercedMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Class<?>> coercedMap = (Map<Class<?>, Class<?>>) coercedMapField.get(options);

        // Capture the map size before any user‑defined coercions
        int sizeBefore = coercedMap.size();

        // Act: add a valid coercion (Integer -> String)
        String sourceClassName = "java.lang.Integer";
        Class<?> destClass = String.class;
        builder.coerceClass(sourceClassName, destClass);

        // Assert: the map should now contain the mapping we added
        assertTrue("Coerced types map should contain the source class as a key",
                coercedMap.containsKey(Integer.class));
        assertEquals("Destination class should be mapped correctly",
                String.class, coercedMap.get(Integer.class));

        // The size should have increased by exactly one (unless the key already existed)
        int sizeAfterValid = coercedMap.size();
        assertTrue("Map size should have increased by at most one after a valid entry",
                sizeAfterValid == sizeBefore || sizeAfterValid == sizeBefore + 1);

        // Additional check: a non‑existent class name should not modify the map
        builder.coerceClass("non.existent.ClassName", Double.class);
        int sizeAfterInvalid = coercedMap.size();

        // The size must remain exactly as it was after the valid insertion
        assertEquals("Map size should remain unchanged after invalid class name",
                sizeAfterValid, sizeAfterInvalid);
    }
}
