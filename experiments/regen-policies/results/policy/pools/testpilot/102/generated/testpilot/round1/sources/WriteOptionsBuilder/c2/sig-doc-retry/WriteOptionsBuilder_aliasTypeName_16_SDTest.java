package com.cedarsoftware.io;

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

        // The alias information is stored inside the WriteOptions instance that the builder creates.
        // Retrieve that instance.
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        WriteOptions options = (WriteOptions) optionsField.get(builder);

        // Use reflection to obtain the internal alias map from WriteOptions.
        Field aliasField = WriteOptions.class.getDeclaredField("typeAliases");
        aliasField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> aliasMap = (Map<String, String>) aliasField.get(options);

        // Assert – the map must exist and contain the expected entry.
        assertNotNull("The internal type alias map should be created", aliasMap);
        assertEquals("The alias should be stored for the given class",
                "DUMMY_ALIAS", aliasMap.get(Dummy.class.getName()));
    }
}
