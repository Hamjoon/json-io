package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import java.util.Map;
import java.util.HashMap;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_aliasTypeNames_36_SBTest {

    @Test
    public void testAliasTypeNames() throws Exception {
        // Arrange – create a builder and a map with two distinct aliases
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        Map<String, String> aliases = new HashMap<>();
        aliases.put("AliasOne", "com.example.TypeOne");
        aliases.put("AliasTwo", "com.example.TypeTwo");

        // Act – add the aliases via the method under test
        builder.aliasTypeNames(aliases);

        // Assert – the internal alias map must contain exactly the entries we added
        Field field = ReadOptionsBuilder.class.getDeclaredField("aliasTypeNames");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> internalMap = (Map<String, String>) field.get(builder);
        assertEquals("Internal alias map should match the supplied map", aliases, internalMap);

        // Act & Assert – adding a duplicate alias with a *different* type should fail
        Map<String, String> duplicate = new HashMap<>();
        duplicate.put("AliasOne", "com.example.DifferentType");
        try {
            builder.aliasTypeNames(duplicate);
            fail("Expected IllegalArgumentException when adding a duplicate alias with a different type");
        } catch (IllegalArgumentException expected) {
            // expected exception – test passes
        }
    }
}
