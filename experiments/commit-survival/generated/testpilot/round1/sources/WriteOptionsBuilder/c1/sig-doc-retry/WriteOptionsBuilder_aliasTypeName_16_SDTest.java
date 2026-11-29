package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_aliasTypeName_16_SDTest {

    @Test
    public void testAliasTypeName() throws Exception {
        // Arrange – create a builder and register an alias that is guaranteed not to clash
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        // Use a unique alias that is not pre‑registered by json‑io (e.g., "ALIAS_16")
        WriteOptionsBuilder returned = builder.aliasTypeName("java.util.ArrayList", "ALIAS_16");

        // Verify that the builder returns itself for fluent chaining
        assertSame("aliasTypeName should return the same builder instance for chaining", builder, returned);

        // Act – build the WriteOptions instance
        Object writeOptions = builder.build();

        // Find the private field that holds the alias map.
        // The json‑io library uses either "typeNameAliases" or "typeNameAliasMap".
        Field aliasField;
        try {
            aliasField = writeOptions.getClass().getDeclaredField("typeNameAliases");
        } catch (NoSuchFieldException e) {
            try {
                aliasField = writeOptions.getClass().getDeclaredField("typeNameAliasMap");
            } catch (NoSuchFieldException ex) {
                fail("Unable to locate the alias map field in WriteOptions");
                return; // never reached
            }
        }
        aliasField.setAccessible(true);

        @SuppressWarnings("unchecked")
        Map<String, String> aliasMap = (Map<String, String>) aliasField.get(writeOptions);

        // Assert – the map contains the expected alias entry
        assertNotNull("Alias map should not be null", aliasMap);
        assertEquals("Alias for java.util.ArrayList should be 'ALIAS_16'",
                "ALIAS_16", aliasMap.get("java.util.ArrayList"));
    }
}
