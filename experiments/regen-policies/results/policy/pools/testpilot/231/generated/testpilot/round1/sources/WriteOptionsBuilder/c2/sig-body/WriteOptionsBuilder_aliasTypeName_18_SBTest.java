package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.Map;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_aliasTypeName_18_SBTest {

    @Test
    public void testAliasTypeName() throws Exception {
        // Arrange
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        Class<?> type = String.class;
        String alias = "myStringAlias";

        // Act
        WriteOptionsBuilder returned = builder.aliasTypeName(type, alias);

        // Verify that the builder is returned (fluent API)
        assertSame("aliasTypeName should return the same builder instance", builder, returned);

        // Use reflection to reach the private 'options' field inside the builder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // Use reflection again to reach the private 'aliasTypeNames' map inside the options object
        Field aliasMapField = options.getClass().getDeclaredField("aliasTypeNames");
        aliasMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> aliasMap = (Map<String, String>) aliasMapField.get(options);

        // Assert that the map contains the expected entry
        assertNotNull("aliasTypeNames map should not be null", aliasMap);
        assertTrue("aliasTypeNames map should contain the type name as key",
                aliasMap.containsKey(type.getName()));
        assertEquals("Alias value should match the one supplied",
                alias, aliasMap.get(type.getName()));
    }
}
