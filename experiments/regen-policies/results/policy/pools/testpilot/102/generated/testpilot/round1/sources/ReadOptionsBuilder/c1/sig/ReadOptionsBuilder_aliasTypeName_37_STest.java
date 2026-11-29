package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import java.util.Map;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_aliasTypeName_37_STest {

    // Simple class used for aliasing
    private static class Dummy {}

    @Test
    public void testAliasTypeName() throws Exception {
        // Build a ReadOptions instance with an alias for Dummy
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.aliasTypeName(Dummy.class, "myDummy");
        ReadOptions options = builder.build();

        // Use reflection to obtain the internal alias map (named "typeAliases" in ReadOptions)
        Field aliasField = ReadOptions.class.getDeclaredField("typeAliases");
        aliasField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Class<?>> aliasMap = (Map<String, Class<?>>) aliasField.get(options);

        // Verify that the alias map contains the expected entry
        assertNotNull("Alias map should not be null", aliasMap);
        assertTrue("Alias map should contain the alias key", aliasMap.containsKey("myDummy"));
        assertEquals("Alias should map to the Dummy class", Dummy.class, aliasMap.get("myDummy"));
    }
}
