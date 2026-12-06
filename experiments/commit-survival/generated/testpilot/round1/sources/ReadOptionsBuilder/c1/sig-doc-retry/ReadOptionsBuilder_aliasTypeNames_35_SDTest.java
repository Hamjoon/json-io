package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_aliasTypeNames_35_SDTest {

    @Test
    public void testAliasTypeNames() throws Exception {
        // Prepare a map with a single alias entry
        Map<String, String> original = new HashMap<>();
        original.put("java.util.ArrayList", "MyList");

        // Create a builder and invoke aliasTypeNames(...)
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ReadOptionsBuilder returned = builder.aliasTypeNames(original);

        // The method should return the same builder instance for chaining
        assertSame("aliasTypeNames should return the same builder instance", builder, returned);

        // Change the original map after the call – the builder must not see this change
        original.put("java.util.HashMap", "MyMap");

        /*
         * In the current json‑io implementation the alias map is stored inside a
         * private `ReadOptions options` field of the builder.  The `ReadOptions`
         * class, in turn, holds the map in a field called `typeNameAliases`.
         *
         * The test therefore obtains the `options` object first and then the
         * `typeNameAliases` map via reflection.
         */
        // 1️⃣ Get the private `options` field from the builder
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // 2️⃣ From the `ReadOptions` instance obtain the private `typeNameAliases` map
        Field aliasField = options.getClass().getDeclaredField("typeNameAliases");
        aliasField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> internalMap = (Map<String, String>) aliasField.get(options);

        // The internal map should contain only the entry that existed at the time of the call
        assertEquals("Internal alias map should contain exactly one entry", 1, internalMap.size());
        assertTrue("Internal map should contain the original key",
                internalMap.containsKey("java.util.ArrayList"));
        assertEquals("Internal map should map to the original alias value",
                "MyList", internalMap.get("java.util.ArrayList"));

        // The newly added entry to the original map must not be present in the builder's map
        assertFalse("Internal map must not contain entries added after the call",
                internalMap.containsKey("java.util.HashMap"));
    }
}
