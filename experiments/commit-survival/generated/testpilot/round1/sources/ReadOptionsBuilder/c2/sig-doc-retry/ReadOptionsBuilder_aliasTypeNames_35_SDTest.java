package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import java.util.HashMap;
import java.util.Map;
import java.lang.reflect.Field;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_aliasTypeNames_35_SDTest {

    @Test
    public void testAliasTypeNames() throws Exception {
        // Arrange: create a mutable map with a single alias entry
        Map<String, String> original = new HashMap<>();
        original.put("java.util.ArrayList", "MyList");

        // Act: configure the builder with the map
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ReadOptionsBuilder returned = builder.aliasTypeNames(original);

        // Assert: the builder returns itself for chaining
        assertSame("aliasTypeNames should return the same builder instance", builder, returned);

        // Mutate the original map after it has been passed to the builder
        original.put("java.util.HashMap", "MyMap");

        // Build the ReadOptions and retrieve the internal alias map via reflection
        ReadOptions options = builder.build();
        @SuppressWarnings("unchecked")
        Map<String, String> aliasMap = (Map<String, String>) getField(options, "aliasTypeNames");

        // Verify that the builder made a defensive copy – the new entry must NOT be present
        assertEquals("Alias map should contain exactly one entry", 1, aliasMap.size());
        assertTrue("Alias map should contain the original entry",
                aliasMap.containsKey("java.util.ArrayList") &&
                "MyList".equals(aliasMap.get("java.util.ArrayList")));

        // Verify that the unexpected entry is absent
        assertFalse("Alias map should not contain the entry added after configuration",
                aliasMap.containsKey("java.util.HashMap"));
    }

    /**
     * Utility method to read a (possibly private) field via reflection.
     *
     * @param target    the object from which to read the field
     * @param fieldName the name of the field
     * @return the value of the field
     * @throws Exception if reflection fails
     */
    private static Object getField(Object target, String fieldName) throws Exception {
        Class<?> clazz = target.getClass();
        Field field = null;
        // Walk the class hierarchy to find the field
        while (clazz != null) {
            try {
                field = clazz.getDeclaredField(fieldName);
                break;
            } catch (NoSuchFieldException e) {
                clazz = clazz.getSuperclass();
            }
        }
        if (field == null) {
            throw new NoSuchFieldException("Field '" + fieldName + "' not found in class hierarchy.");
        }
        field.setAccessible(true);
        return field.get(target);
    }
}
