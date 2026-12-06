package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import java.util.HashMap;
import java.util.Map;
import java.lang.reflect.Field;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_aliasTypeNames_36_STest {

    @Test
    public void testAliasTypeNames() throws Exception {
        // Prepare a map with a single alias entry
        Map<String, String> original = new HashMap<>();
        original.put("MyAlias", "com.example.MyClass");

        // Create the builder and set the alias map
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ReadOptionsBuilder returned = builder.aliasTypeNames(original);

        // The builder should return itself to allow method‑chaining
        assertSame("aliasTypeNames should return the same builder instance", builder, returned);

        // Build the ReadOptions instance
        ReadOptions options = builder.build();
        assertNotNull("ReadOptions should not be null after build()", options);

        // Retrieve the stored alias map via reflection (ReadOptions does not expose a public getter)
        Field aliasField = options.getClass().getDeclaredField("aliasTypeNames");
        aliasField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> stored = (Map<String, String>) aliasField.get(options);
        assertNotNull("Stored alias map should not be null", stored);

        // The stored map must contain the entry we supplied (the builder adds default aliases as well)
        assertTrue("Stored alias map should contain our alias key", stored.containsKey("MyAlias"));
        assertEquals("Stored alias map should map our alias to the correct class name",
                "com.example.MyClass", stored.get("MyAlias"));

        // Ensure the stored map is a defensive copy (modifying the original after build does not affect it)
        original.put("AnotherAlias", "com.example.AnotherClass");
        assertFalse("Stored alias map must not reflect changes made to the original map after build()",
                stored.containsKey("AnotherAlias"));
    }
}
