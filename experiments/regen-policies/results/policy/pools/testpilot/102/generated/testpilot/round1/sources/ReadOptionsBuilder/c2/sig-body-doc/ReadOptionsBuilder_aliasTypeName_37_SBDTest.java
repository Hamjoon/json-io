package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.Map;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_aliasTypeName_37_SBDTest {

    @Test
    public void testAliasTypeName() throws Exception {
        // Arrange – create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act – add an alias for java.lang.String
        builder.aliasTypeName(String.class, "Str");

        // Use reflection to obtain the private map that stores the aliases.
        Field aliasesField = ReadOptionsBuilder.class.getDeclaredField("typeAliases");
        aliasesField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> aliasMap = (Map<String, String>) aliasesField.get(builder);

        // Assert – the map contains the expected entry
        assertNotNull("Alias map should not be null", aliasMap);
        assertEquals("Alias for java.lang.String should be 'Str'",
                "Str", aliasMap.get(String.class.getName()));
        assertTrue("Alias map should contain the key for java.lang.String",
                aliasMap.containsKey(String.class.getName()));

        // Additional check – chaining works and a second alias is stored correctly
        builder.aliasTypeName(Integer.class, "Int")
               .aliasTypeName(Double.class, "Dbl");

        // Refresh the map reference (the same map instance is used, but we read again for clarity)
        @SuppressWarnings("unchecked")
        Map<String, String> refreshedMap = (Map<String, String>) aliasesField.get(builder);

        assertEquals("Int", refreshedMap.get(Integer.class.getName()));
        assertEquals("Dbl", refreshedMap.get(Double.class.getName()));
    }
}
