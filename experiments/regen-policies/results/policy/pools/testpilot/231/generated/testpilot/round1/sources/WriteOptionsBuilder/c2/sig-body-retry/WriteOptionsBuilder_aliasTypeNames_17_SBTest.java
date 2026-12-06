package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_aliasTypeNames_17_SBTest {

    @Test
    public void testAliasTypeNames() throws Exception {
        // Arrange: create a builder and a map of aliases using real, loadable classes
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        Map<String, String> aliases = new HashMap<>();
        // Use classes that are guaranteed to be on the classpath
        aliases.put("java.lang.String", "StringAlias");
        aliases.put("java.util.ArrayList", "ArrayListAlias");

        // Act: invoke the method under test
        WriteOptionsBuilder returned = builder.aliasTypeNames(aliases);

        // Assert: the method returns the same builder (fluent API)
        assertSame("aliasTypeNames should return the same builder instance", builder, returned);

        // Use reflection to obtain the internal alias map (named 'typeAliases' in the source)
        Field aliasField = WriteOptionsBuilder.class.getDeclaredField("typeAliases");
        aliasField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> internalMap = (Map<String, String>) aliasField.get(builder);

        // Verify that each entry from the supplied map is present in the internal map
        assertNotNull("Internal alias map should not be null", internalMap);
        assertEquals("Internal alias map should contain exactly the supplied entries",
                aliases.size(), internalMap.size());
        for (Map.Entry<String, String> e : aliases.entrySet()) {
            assertTrue("Alias for " + e.getKey() + " should be present",
                    internalMap.containsKey(e.getKey()));
            assertEquals("Alias value should match", e.getValue(), internalMap.get(e.getKey()));
        }
    }
}
