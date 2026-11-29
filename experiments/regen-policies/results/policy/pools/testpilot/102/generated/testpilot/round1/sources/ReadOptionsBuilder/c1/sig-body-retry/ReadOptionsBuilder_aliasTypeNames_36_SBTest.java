package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import java.util.HashMap;
import java.util.Map;
import java.lang.reflect.Field;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_aliasTypeNames_36_SBTest {

    @Test
    public void testAliasTypeNames() throws Exception {
        // Prepare a map of alias -> fully‑qualified class name
        Map<String, String> aliasMap = new HashMap<>();
        aliasMap.put("myAlias", "com.example.MyClass");
        aliasMap.put("yourAlias", "com.example.YourClass");

        // Apply the alias map to the builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.aliasTypeNames(aliasMap);

        // Build the ReadOptions
        ReadOptions options = builder.build();

        // Retrieve the stored alias map via reflection (the public API does not expose it)
        @SuppressWarnings("unchecked")
        Map<String, String> result = (Map<String, String>) getPrivateField(options, "aliasTypeNames");

        // Verify that the alias map was correctly transferred
        assertNotNull("Alias map should not be null", result);
        assertEquals("Alias map should contain exactly 2 entries", 2, result.size());
        assertEquals("com.example.MyClass", result.get("myAlias"));
        assertEquals("com.example.YourClass", result.get("yourAlias"));
    }

    /**
     * Utility method to read a private field from an object using reflection.
     *
     * @param target    the object from which to read the field
     * @param fieldName the name of the private field
     * @return the value of the field
     * @throws NoSuchFieldException   if the field does not exist
     * @throws IllegalAccessException if the field cannot be accessed
     */
    private static Object getPrivateField(Object target, String fieldName)
            throws NoSuchFieldException, IllegalAccessException {
        Field field = target.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        return field.get(target);
    }
}
