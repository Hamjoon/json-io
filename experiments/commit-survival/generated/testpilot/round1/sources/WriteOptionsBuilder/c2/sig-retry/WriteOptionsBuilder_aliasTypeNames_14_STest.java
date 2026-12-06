package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import java.util.HashMap;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_aliasTypeNames_14_STest {

    @Test
    public void testAliasTypeNames() {
        // Prepare a map of type name aliases
        Map<String, String> originalAliases = new HashMap<>();
        originalAliases.put("com.example.Foo", "FooAlias");
        originalAliases.put("com.example.Bar", "BarAlias");

        // Build WriteOptions using the alias map
        WriteOptionsBuilder builder = new WriteOptionsBuilder()
                .aliasTypeNames(originalAliases);
        WriteOptions options = builder.build();

        // Verify that the options contain the same alias entries.
        // WriteOptions exposes the alias map via the aliasTypeNames() method.
        Map<String, String> resultAliases = options.aliasTypeNames();
        assertEquals("Alias map should be copied into WriteOptions", originalAliases, resultAliases);

        // Modify the original map after building to ensure a defensive copy was made.
        originalAliases.put("com.example.Baz", "BazAlias");
        assertNotEquals(
                "WriteOptions should retain the original snapshot, not reflect later changes",
                originalAliases,
                resultAliases);
    }
}
