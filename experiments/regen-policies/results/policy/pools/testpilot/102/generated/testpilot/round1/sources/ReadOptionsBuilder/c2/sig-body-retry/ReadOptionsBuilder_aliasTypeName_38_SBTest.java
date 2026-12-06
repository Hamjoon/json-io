package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_aliasTypeName_38_SBTest {

    @Test
    public void testAliasTypeName() {
        // Arrange: create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: add an alias and capture the returned builder (should be the same instance)
        ReadOptionsBuilder returned = builder.aliasTypeName("java.util.ArrayList", "MyList");

        // Assert: the method returns the same builder instance (fluent API)
        assertSame("aliasTypeName should return the same builder for chaining", builder, returned);

        // Build the ReadOptions to inspect the internal alias map
        ReadOptions options = builder.build();

        // The alias map should contain the mapping we added
        // ReadOptions exposes its type‑alias map via getAliases()
        Map<String, String> typeAliases = options.getAliases();
        assertNotNull("typeAliases map should not be null", typeAliases);
        assertEquals("Alias for java.util.ArrayList should be MyList",
                     "MyList", typeAliases.get("java.util.ArrayList"));
    }
}
