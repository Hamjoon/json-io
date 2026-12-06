package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_aliasTypeName_16_SBDTest {

    /** Simple class used only for testing alias registration. */
    private static class Dummy {}

    @Test
    public void testAliasTypeName() throws Exception {
        // Arrange
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        String typeName = Dummy.class.getName();   // fully‑qualified name of the test class
        String alias = "DummyAlias";

        // Act – call the method under test and verify that it returns the same builder (fluent API)
        WriteOptionsBuilder returned = builder.aliasTypeName(typeName, alias);
        assertSame("aliasTypeName should return the same builder instance for chaining", builder, returned);

        // Use reflection to obtain the private map that stores the aliases.
        Field aliasMapField = WriteOptionsBuilder.class.getDeclaredField("typeAliases");
        aliasMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> aliasMap = (Map<String, String>) aliasMapField.get(builder);

        // Assert – the map must contain the supplied alias.
        assertNotNull("Alias map should have been created", aliasMap);
        assertTrue("Alias map should contain the type name as a key", aliasMap.containsKey(typeName));
        assertEquals("Alias map should map the type name to the supplied alias", alias, aliasMap.get(typeName));
    }
}
