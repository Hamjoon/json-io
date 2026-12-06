package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import java.util.HashMap;
import java.util.Map;
import java.lang.reflect.Field;
import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_aliasTypeNames_17_STest {

    @Test
    public void testAliasTypeNames() throws Exception {
        // Prepare a map of type aliases
        Map<String, String> originalAliases = new HashMap<>();
        originalAliases.put("java.util.ArrayList", "list");
        originalAliases.put("java.lang.Integer", "int");

        // Build the WriteOptions using the builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        builder.aliasTypeNames(originalAliases);
        WriteOptions options = builder.build();

        // Retrieve the internal alias map via reflection (WriteOptions does not expose a public getter)
        @SuppressWarnings("unchecked")
        Map<String, String> builtAliases = (Map<String, String>) getPrivateField(options, "aliasTypeNames");

        // Verify that the aliases are present in the resulting WriteOptions
        assertNotNull("Alias map should not be null", builtAliases);
        assertEquals("list", builtAliases.get("java.util.ArrayList"));
        assertEquals("int", builtAliases.get("java.lang.Integer"));
        assertEquals(2, builtAliases.size());

        // Modify the original map after building to ensure the builder made a defensive copy
        originalAliases.put("java.util.HashMap", "map");
        assertNull("Built options should not reflect changes made to the original map after build",
                builtAliases.get("java.util.HashMap"));
    }

    /**
     * Utility method to read a private field via reflection.
     *
     * @param target the object from which to read the field
     * @param fieldName the name of the private field
     * @return the value of the field
     * @throws Exception if reflection fails
     */
    private static Object getPrivateField(Object target, String fieldName) throws Exception {
        Field field = target.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        return field.get(target);
    }
}
