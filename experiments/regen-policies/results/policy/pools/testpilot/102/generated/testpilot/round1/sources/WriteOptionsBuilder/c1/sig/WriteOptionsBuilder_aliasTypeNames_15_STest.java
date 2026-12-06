package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_aliasTypeNames_15_STest {

    @Test
    public void testAliasTypeNames() throws Exception {
        // Arrange – create a builder and a map of type‑name aliases
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        Map<String, String> aliases = new HashMap<>();
        aliases.put("java.util.Date", "DateAlias");
        aliases.put("java.lang.Integer", "IntAlias");

        // Act – set the aliases on the builder
        builder.aliasTypeNames(aliases);

        // Assert – the builder must retain the supplied map (or an equal copy)
        // The internal field name in WriteOptionsBuilder is "typeAliases"
        Field field = WriteOptionsBuilder.class.getDeclaredField("typeAliases");
        field.setAccessible(true);
        Object stored = field.get(builder);

        assertNotNull("The internal alias map should not be null", stored);
        assertTrue("The internal alias map should be a Map", stored instanceof Map);

        @SuppressWarnings("unchecked")
        Map<String, String> storedMap = (Map<String, String>) stored;

        // The stored map should contain exactly the entries we supplied
        assertEquals("The stored alias map should be equal to the supplied map", aliases, storedMap);
    }
}
