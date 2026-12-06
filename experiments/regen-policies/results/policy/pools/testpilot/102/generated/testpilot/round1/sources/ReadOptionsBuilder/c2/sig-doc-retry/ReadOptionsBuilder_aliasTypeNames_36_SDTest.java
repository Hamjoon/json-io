package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import java.util.HashMap;
import java.util.Map;
import java.lang.reflect.Field;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_aliasTypeNames_36_SDTest {

    @Test
    public void testAliasTypeNames() throws Exception {
        // Prepare a map with a single alias entry
        Map<String, String> original = new HashMap<>();
        original.put("java.util.ArrayList", "Array");

        // Create a builder and set the alias map
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ReadOptionsBuilder returned = builder.aliasTypeNames(original);

        // The builder should return itself for chaining
        assertSame("aliasTypeNames should return the same builder instance", builder, returned);

        // Build the ReadOptions
        ReadOptions options = builder.build();

        // Use reflection to obtain the stored alias map (the public getter is not available)
        Field field = options.getClass().getDeclaredField("aliasTypeNames");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> stored = (Map<String, String>) field.get(options);

        // The stored map must contain the alias we supplied
        assertEquals("Array", stored.get("java.util.ArrayList"));

        // The stored map must be a copy, not the original reference
        assertNotSame("The alias map should be copied, not the original instance", original, stored);

        // Mutate the original map after the builder call
        original.put("java.util.HashMap", "Map");

        // The stored map must not reflect the mutation
        assertNull("Stored alias map must not be affected by later changes to the original map",
                stored.get("java.util.HashMap"));
    }
}
