package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_aliasTypeName_16_SBTest {

    @Test
    public void testAliasTypeName() throws Exception {
        // Arrange – create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act – add an alias and capture the returned builder.
        // Use real classes that are guaranteed to exist on the classpath.
        String className1 = java.util.HashMap.class.getName();   // "java.util.HashMap"
        String alias1     = "HM";

        WriteOptionsBuilder returned = builder.aliasTypeName(className1, alias1);

        // Assert – the method should be fluent (return the same instance)
        assertSame("aliasTypeName should return the same builder for chaining", builder, returned);

        // Use reflection to locate the internal map that stores the aliases.
        // The exact field name may vary between library versions, so we locate the first
        // field whose type is assignable from java.util.Map.
        Field aliasMapField = null;
        for (Field f : WriteOptionsBuilder.class.getDeclaredFields()) {
            if (Map.class.isAssignableFrom(f.getType())) {
                aliasMapField = f;
                break;
            }
        }
        assertNotNull("WriteOptionsBuilder should contain a Map field for type aliases", aliasMapField);
        aliasMapField.setAccessible(true);

        @SuppressWarnings("unchecked")
        Map<String, String> aliasMap = (Map<String, String>) aliasMapField.get(builder);
        assertNotNull("Alias map should not be null after adding an alias", aliasMap);

        // Verify that the alias was stored correctly
        assertEquals("Alias for " + className1 + " should be '" + alias1 + "'",
                     alias1, aliasMap.get(className1));
        assertEquals("Alias map should contain exactly one entry after first addition",
                     1, aliasMap.size());

        // Add a second alias and verify the map updates correctly
        String className2 = java.util.ArrayList.class.getName(); // "java.util.ArrayList"
        String alias2     = "AL";

        builder.aliasTypeName(className2, alias2);
        assertEquals("Alias for " + className2 + " should be '" + alias2 + "'",
                     alias2, aliasMap.get(className2));
        assertEquals("Alias map should contain two entries after second addition",
                     2, aliasMap.size());
    }
}
