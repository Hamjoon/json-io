package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.util.Map;

/**
 * Tests for {@link ReadOptionsBuilder#aliasTypeName(Class, String)}.
 */
public class ReadOptionsBuilder_aliasTypeName_37_SDTest {

    /** Simple class used for aliasing in the test. */
    public static class Dummy {}

    @Test
    public void testAliasTypeName() throws Exception {
        // Arrange: create a builder and define an alias for Dummy.class
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        String alias = "MyDummy";

        // Act: register the alias and build the ReadOptions instance
        builder.aliasTypeName(Dummy.class, alias);
        ReadOptions options = builder.build();

        // Assert: the alias map inside ReadOptions contains the expected entry.
        // The alias map is stored in a private field; its name changed in newer
        // versions of json‑io.  Try the historic name first, then fall back to the
        // current name.
        Field f;
        try {
            f = ReadOptions.class.getDeclaredField("typeAliases");   // older versions
        } catch (NoSuchFieldException e) {
            f = ReadOptions.class.getDeclaredField("typeAliasMap"); // newer versions
        }
        f.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Class<?>> aliasMap = (Map<String, Class<?>>) f.get(options);

        assertNotNull("Alias map should not be null", aliasMap);
        assertTrue("Alias map should contain the alias key", aliasMap.containsKey(alias));
        assertEquals("Alias should map to the correct class",
                Dummy.class, aliasMap.get(alias));
    }
}
