package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_aliasTypeName_17_STest {

    @SuppressWarnings("unchecked")
    private static Map<String, String> getAliasMap(WriteOptions options) throws Exception {
        Field f = WriteOptions.class.getDeclaredField("typeNameAliasMap");
        f.setAccessible(true);
        return (Map<String, String>) f.get(options);
    }

    @Test
    public void testAliasTypeName() throws Exception {
        // Arrange – create a builder and register an alias for a fully‑qualified type name
        WriteOptionsBuilder builder = new WriteOptionsBuilder()
                .aliasTypeName("com.example.Foo", "FooAlias");

        // Act – build the WriteOptions instance
        WriteOptions options = builder.build();

        // Assert – the alias map is present and contains the expected entry
        assertNotNull("WriteOptions should not be null", options);
        Map<String, String> aliasMap = getAliasMap(options);
        assertNotNull("Alias map should be created", aliasMap);
        assertEquals("Alias for com.example.Foo should be FooAlias",
                "FooAlias", aliasMap.get("com.example.Foo"));

        // Additional check – re‑assigning an alias for the same type overwrites the previous value
        builder.aliasTypeName("com.example.Foo", "NewAlias");
        WriteOptions updatedOptions = builder.build();
        Map<String, String> updatedAliasMap = getAliasMap(updatedOptions);
        assertEquals("Alias should be overwritten with NewAlias",
                "NewAlias", updatedAliasMap.get("com.example.Foo"));
    }
}
