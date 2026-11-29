package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import java.util.HashMap;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_aliasTypeNames_36_STest {

    @Test
    public void testAliasTypeNames() {
        // Prepare a map of type aliases
        Map<String, String> aliasMap = new HashMap<>();
        aliasMap.put("com.example.Foo", "FooAlias");
        aliasMap.put("java.util.ArrayList", "ListAlias");

        // Build the ReadOptions using the builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.aliasTypeNames(aliasMap);
        ReadOptions options = builder.build();

        // The options should contain exactly the aliases we supplied
        assertEquals("Alias map should be stored unchanged in ReadOptions",
                     aliasMap, options.getAliasTypeNames());

        // Verify that the builder made a defensive copy – mutating the original map
        // after building must not affect the stored map inside ReadOptions.
        aliasMap.put("com.example.Bar", "BarAlias");
        assertFalse("ReadOptions must not reflect changes made to the original map after build",
                    options.getAliasTypeNames().containsKey("com.example.Bar"));
    }
}
