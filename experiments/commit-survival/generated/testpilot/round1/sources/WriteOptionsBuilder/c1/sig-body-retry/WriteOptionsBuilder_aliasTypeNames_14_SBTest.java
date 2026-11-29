package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_aliasTypeNames_14_SBTest {

    @Test
    public void testAliasTypeNames() throws Exception {
        // Arrange – create a builder and a map of type‑name → alias entries.
        // Use real classes that are guaranteed to be on the class‑path so that
        // WriteOptionsBuilder does not reject them.
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        Map<String, String> aliases = new HashMap<>();
        aliases.put("java.lang.String", "StrAlias");
        aliases.put("java.util.ArrayList", "ListAlias");

        // Act – invoke the method under test.
        WriteOptionsBuilder returned = builder.aliasTypeNames(aliases);

        // Assert – the method returns the same builder (fluent API).
        assertSame("aliasTypeNames should return the same builder instance", builder, returned);

        // Find the internal map that stores the aliases (its exact name is not part of the public API).
        // The implementation keeps a Map<String,String> field; we locate the first such field.
        Map<String, String> internalAliasMap = null;
        for (Field field : WriteOptionsBuilder.class.getDeclaredFields()) {
            if (Map.class.isAssignableFrom(field.getType())) {
                field.setAccessible(true);
                Object value = field.get(builder);
                if (value instanceof Map) {
                    //noinspection unchecked
                    internalAliasMap = (Map<String, String>) value;
                    break;
                }
            }
        }

        // Verify that we located the internal map.
        assertNotNull("Could not locate the internal alias map inside WriteOptionsBuilder", internalAliasMap);

        // Verify that all supplied aliases are present and correct.
        assertEquals("Alias map should contain exactly the supplied entries", 2, internalAliasMap.size());
        assertEquals("StrAlias", internalAliasMap.get("java.lang.String"));
        assertEquals("ListAlias", internalAliasMap.get("java.util.ArrayList"));
    }
}
