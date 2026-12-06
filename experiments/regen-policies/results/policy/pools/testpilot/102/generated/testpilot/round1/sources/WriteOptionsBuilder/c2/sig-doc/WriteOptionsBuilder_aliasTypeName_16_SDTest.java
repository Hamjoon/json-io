package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.util.Map;

/**
 * Tests for {@link WriteOptionsBuilder#aliasTypeName(Class, String)}.
 */
public class WriteOptionsBuilder_aliasTypeName_16_SDTest {

    // Simple dummy class used for aliasing
    static class Dummy {}

    @Test
    public void testAliasTypeName() throws Exception {
        // Arrange
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act
        builder.aliasTypeName(Dummy.class, "DUMMY_ALIAS");

        // Assert – use reflection to inspect the internal alias map
        Field aliasField = WriteOptionsBuilder.class.getDeclaredField("typeAliases");
        aliasField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> aliasMap = (Map<String, String>) aliasField.get(builder);

        assertNotNull("The internal type alias map should be created", aliasMap);
        assertEquals("The alias should be stored for the given class",
                "DUMMY_ALIAS", aliasMap.get(Dummy.class.getName()));
    }
}
