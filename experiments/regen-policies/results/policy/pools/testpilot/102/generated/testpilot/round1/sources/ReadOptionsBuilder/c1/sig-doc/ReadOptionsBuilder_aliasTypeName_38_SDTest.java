package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_aliasTypeName_38_SDTest {

    @Test
    public void testAliasTypeName() {
        // Arrange – create a builder and define an alias for a fully‑qualified class name
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        String typeName = "java.util.ArrayList";
        String alias    = "ListAlias";

        // Act – invoke the method under test and capture the returned builder for chaining verification
        ReadOptionsBuilder returned = builder.aliasTypeName(typeName, alias);

        // Assert – the method should return the same builder instance (fluent API)
        assertSame("aliasTypeName should return the same builder for chaining", builder, returned);

        // Build the ReadOptions and retrieve the alias map
        ReadOptions options = builder.build();
        Map<String, String> aliasMap = options.getAliasMap();

        // Verify that the alias map contains the expected entry
        assertNotNull("Alias map must not be null", aliasMap);
        assertEquals("Alias map should contain the correct type name for the alias",
                     typeName, aliasMap.get(alias));
    }
}
