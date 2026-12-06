package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_aliasTypeNames_15_SBTest {

    @Test
    public void testAliasTypeNames() {
        // Arrange – create a builder and a map of type‑name → alias pairs.
        // Use real classes that are guaranteed to exist on the classpath.
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        Map<String, String> aliases = new LinkedHashMap<>();
        aliases.put("java.lang.String", "StrAlias");
        aliases.put("java.util.Date",   "DateAlias");

        // Act – invoke the method under test.
        WriteOptionsBuilder returned = builder.aliasTypeNames(aliases);

        // Assert – the method must be fluent.
        assertSame("aliasTypeNames should return the same builder instance for chaining", builder, returned);

        // Assert – the internal alias map must contain the supplied entries.
        // The field name used by WriteOptionsBuilder is “typeAliases”.
        try {
            java.lang.reflect.Field field = WriteOptionsBuilder.class.getDeclaredField("typeAliases");
            field.setAccessible(true);
            @SuppressWarnings("unchecked")
            Map<String, String> internal = (Map<String, String>) field.get(builder);

            assertNotNull("Internal typeAliases map should not be null", internal);
            assertEquals("Internal map should contain exactly the supplied aliases", 2, internal.size());
            assertEquals("StrAlias", internal.get("java.lang.String"));
            assertEquals("DateAlias", internal.get("java.util.Date"));
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Unable to access WriteOptionsBuilder.typeAliases field: " + e);
        }
    }
}
