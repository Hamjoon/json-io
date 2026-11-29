package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_aliasTypeName_37_STest {

    @Test
    public void testAliasTypeName() {
        // Arrange: create a builder and define an alias for a fully‑qualified type name
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        String originalType = "com.example.Foo";
        String alias = "FooAlias";

        // Act: add the alias and build the ReadOptions instance
        builder.aliasTypeName(originalType, alias);
        ReadOptions options = builder.build();

        // Assert: the alias map inside the built options contains the expected entry
        Map<String, String> aliasMap = options.getAliasMap();
        assertNotNull("Alias map should not be null", aliasMap);
        assertTrue("Alias map should contain the original type name", aliasMap.containsKey(originalType));
        assertEquals("Alias value should match the one supplied", alias, aliasMap.get(originalType));
    }
}
