package com.cedarsoftware.io;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link WriteOptionsBuilder#aliasTypeNames(java.util.Map)}.
 */
public class WriteOptionsBuilder_aliasTypeNames_14_SBTest {

    @Test
    public void testAliasTypeNames() throws Exception {
        // Prepare a map with a couple of alias → type name pairs
        Map<String, String> aliases = new HashMap<>();
        aliases.put("AliasA", "com.example.TypeA");
        aliases.put("AliasB", "com.example.TypeB");

        // Create a fresh builder (no need for a spy – we will inspect the internal state)
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Invoke the method under test
        WriteOptionsBuilder returned = builder.aliasTypeNames(aliases);

        // The method should be fluent – it must return the same builder instance
        assertSame("aliasTypeNames should return the same builder instance", builder, returned);

        // Verify that the internal alias map now contains the supplied entries.
        // The map is stored in a private field called "typeAliases" inside WriteOptionsBuilder.
        Field aliasField = WriteOptionsBuilder.class.getDeclaredField("typeAliases");
        aliasField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> internalMap = (Map<String, String>) aliasField.get(builder);

        // The internal map should contain exactly the entries we added.
        assertEquals("The internal alias map should match the supplied aliases", aliases, internalMap);
    }
}
