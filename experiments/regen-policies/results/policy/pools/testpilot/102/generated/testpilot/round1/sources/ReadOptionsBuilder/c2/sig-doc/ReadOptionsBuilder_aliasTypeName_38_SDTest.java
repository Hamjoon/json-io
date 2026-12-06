package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_aliasTypeName_38_SDTest {

    @Test
    public void testAliasTypeName() {
        // Arrange: create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: register an alias and capture the returned builder for chaining verification
        ReadOptionsBuilder returned = builder.aliasTypeName("java.util.HashMap", "HM");

        // Assert: the method returns the same builder instance (fluent API)
        assertSame("aliasTypeName should return the same builder for chaining", builder, returned);

        // Build the ReadOptions and inspect the alias map
        ReadOptions options = builder.build();
        Map<String, String> aliasMap = options.getAliasMap();

        // Verify that the alias map is not null and contains the expected entry
        assertNotNull("Alias map should not be null after building options", aliasMap);
        assertEquals("Alias map should contain exactly one entry", 1, aliasMap.size());
        assertEquals("Alias should map to the correct fully‑qualified type name",
                     "java.util.HashMap", aliasMap.get("HM"));
    }
}
