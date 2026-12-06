package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_aliasTypeNames_35_SBTest {

    @Test
    public void testAliasTypeNames() throws Exception {
        // Prepare a map with a couple of alias → fully‑qualified‑type entries
        Map<String, String> aliases = new HashMap<>();
        aliases.put("AliasOne", "com.example.TypeOne");
        aliases.put("AliasTwo", "com.example.TypeTwo");

        // Create a fresh builder and invoke the method under test
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ReadOptionsBuilder returned = builder.aliasTypeNames(aliases);

        // The method should be fluent – it must return the same builder instance
        assertSame("aliasTypeNames should return the same builder for chaining", builder, returned);

        // Use reflection to obtain the internal map that stores the aliases.
        // The field name is inferred from the source comment (aliasTypeNames) – adjust if the
        // actual implementation uses a different name.
        Field field = ReadOptionsBuilder.class.getDeclaredField("aliasTypeNames");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> internalMap = (Map<String, String>) field.get(builder);

        // Verify that the internal map now contains exactly the entries we supplied
        assertNotNull("Internal alias map should not be null after aliasTypeNames()", internalMap);
        assertEquals("Internal alias map should contain the same number of entries as the input map",
                aliases.size(), internalMap.size());
        assertThat("Internal alias map should contain the expected mappings",
                internalMap.entrySet(),
                org.hamcrest.Matchers.containsInAnyOrder(
                        org.hamcrest.Matchers.hasEntry("AliasOne", "com.example.TypeOne"),
                        org.hamcrest.Matchers.hasEntry("AliasTwo", "com.example.TypeTwo")
                ));
    }
}
