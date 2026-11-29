package com.cedarsoftware.io;

import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addPermanentCoercedType_3_SDTest {

    // Dummy source and destination classes for the coercion test
    public static class SourceClass {}
    public static class DestinationClass {}

    /**
     * Verifies that {@code ReadOptionsBuilder.addPermanentCoercedType(Class,Class)} registers a
     * permanent coercion that is automatically visible in subsequently created {@code ReadOptionsBuilder}
     * instances.
     */
    @Test
    public void testAddPermanentCoercedType() throws Exception {
        // Ensure a clean state: remove any existing permanent coercions for our test classes
        clearPermanentCoercionsIfPresent(SourceClass.class);

        // Register the permanent coercion
        ReadOptionsBuilder.addPermanentCoercedType(SourceClass.class, DestinationClass.class);

        // Create a fresh builder – it should have picked up the permanent coercion
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Access the private 'coercedTypes' map inside the builder via reflection
        @SuppressWarnings("unchecked")
        Map<Class<?>, Class<?>> coercedMap = (Map<Class<?>, Class<?>>) getPrivateField(builder, "coercedTypes");

        // Verify that the map contains the expected entry
        assertTrue("Permanent coercion map should contain the source class",
                coercedMap.containsKey(SourceClass.class));
        assertEquals("Permanent coercion should map to the destination class",
                DestinationClass.class, coercedMap.get(SourceClass.class));

        // Clean up: remove the test entry so it does not affect other tests
        clearPermanentCoercionsIfPresent(SourceClass.class);
    }

    /**
     * Removes a permanent coercion entry for the given source class if it exists.
     * This method uses reflection to manipulate the private static map that stores
     * permanent coercions inside {@code ReadOptions}.
     */
    private void clearPermanentCoercionsIfPresent(Class<?> source) throws Exception {
        // The permanent map lives in ReadOptions, not directly in ReadOptionsBuilder
        Field permField = ReadOptions.class.getDeclaredField("PERMANENT_COERCED_TYPES");
        permField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Class<?>> permMap = (Map<Class<?>, Class<?>>) permField.get(null);
        permMap.remove(source);
    }

    /**
     * Utility to fetch a private field value via reflection.
     *
     * @param target    the object containing the field
     * @param fieldName the name of the private field
     * @return the value of the field
     * @throws Exception if reflection fails
     */
    private Object getPrivateField(Object target, String fieldName) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.get(target);
    }
}
