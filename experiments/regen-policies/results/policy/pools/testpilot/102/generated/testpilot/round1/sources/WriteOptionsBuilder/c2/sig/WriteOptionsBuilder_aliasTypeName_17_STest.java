package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_aliasTypeName_17_STest {

    @Test
    public void testAliasTypeName() {
        // Arrange: create a builder and define an alias for a fully‑qualified type name
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        String originalType = "com.example.MyClass";
        String alias = "MyAlias";

        // Act: register the alias and build the WriteOptions instance
        builder.aliasTypeName(originalType, alias);
        WriteOptions options = builder.build();

        // Assert: the resulting WriteOptions must contain the alias mapping
        assertNotNull("WriteOptions should not be null", options);
        Map<String, String> typeAliases = options.getTypeAliases();
        assertNotNull("Type alias map should not be null", typeAliases);
        assertEquals("Alias should be stored correctly", alias, typeAliases.get(originalType));
    }
}
