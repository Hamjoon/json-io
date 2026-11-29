package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_aliasTypeName_37_SBDTest {

    @Test
    public void testAliasTypeName() {
        // Create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Verify that the method returns the same builder instance (for chaining)
        ReadOptionsBuilder returned = builder.aliasTypeName(String.class, "Str");
        assertSame("aliasTypeName should return the same builder for chaining", builder, returned);

        // The builder should expose the type‑alias map via getTypeAliases()
        Map<String, String> aliasMap = builder.getTypeAliases();
        assertNotNull("Alias map should be non‑null", aliasMap);

        // The alias for java.lang.String must be present and correct
        assertEquals("Alias for java.lang.String should be 'Str'",
                "Str", aliasMap.get(String.class.getName()));

        // Ensure that no other type has been inadvertently added
        assertFalse("Alias map should not contain an entry for java.lang.Integer",
                aliasMap.containsKey(Integer.class.getName()));

        // Build the ReadOptions and ensure the build succeeds
        ReadOptions options = builder.build();
        assertNotNull("ReadOptions should not be null after build()", options);
    }
}
