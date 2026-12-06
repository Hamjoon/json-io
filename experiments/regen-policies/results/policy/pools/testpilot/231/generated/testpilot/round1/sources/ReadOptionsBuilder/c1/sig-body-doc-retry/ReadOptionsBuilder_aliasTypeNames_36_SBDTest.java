package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_aliasTypeNames_36_SBDTest {

    @Test
    public void testAliasTypeNames() throws Exception {
        // Prepare a source map with a couple of class‑to‑alias entries
        Map<String, String> source = new HashMap<>();
        source.put("java.util.ArrayList", "ArrayListAlias");
        source.put("java.lang.Integer", "IntAlias");

        // Build the options and apply the alias map
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.aliasTypeNames(source);

        // Build the ReadOptions instance – the alias map is stored there
        ReadOptions options = builder.build();

        // Use reflection to obtain the private field that stores the aliases
        Field aliasField = ReadOptions.class.getDeclaredField("typeAliases");
        aliasField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> internal = (Map<String, String>) aliasField.get(options);

        // The internal map must contain exactly the entries we supplied
        assertEquals("Internal alias map should match the source map", source, internal);

        // Mutate the original map after the call – the builder (and the built options) must not be affected
        source.put("java.util.HashMap", "MapAlias");
        source.put("java.util.ArrayList", "ChangedAlias");

        // Verify that the options' internal map is unchanged
        assertFalse("Builder should not contain newly added key", internal.containsKey("java.util.HashMap"));
        assertEquals("Original alias for ArrayList must remain unchanged",
                "ArrayListAlias", internal.get("java.util.ArrayList"));
    }
}
