package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;

public class ReadOptionsBuilder_aliasTypeName_37_STest {

    @Test
    public void testAliasTypeName() {
        // Arrange: create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: register an alias and capture the returned builder for fluent‑API verification
        ReadOptionsBuilder returned = builder.aliasTypeName("com.example.Foo", "FooAlias");

        // Assert: the method returns the same builder instance (fluent style)
        assertSame("aliasTypeName should return the same builder for chaining", builder, returned);

        // Build the ReadOptions and inspect the internal alias map via the builder (the ReadOptions
        // class does not expose the alias map directly)
        ReadOptions options = builder.build();
        assertNotNull("ReadOptions should not be null after build()", options);

        // The builder retains the alias map, which we can query directly
        Map<String, String> aliasMap = builder.getTypeAliases();
        assertNotNull("Alias map should be initialized", aliasMap);
        assertEquals("Alias map should contain exactly one entry", 1, aliasMap.size());

        // Verify that the alias maps to the correct fully‑qualified type name
        assertEquals("Alias should resolve to the original type name",
                "com.example.Foo", aliasMap.get("FooAlias"));
    }
}
