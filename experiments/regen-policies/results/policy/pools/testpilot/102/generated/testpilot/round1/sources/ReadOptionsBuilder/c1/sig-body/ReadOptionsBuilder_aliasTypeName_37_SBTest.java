package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_aliasTypeName_37_SBTest {

    // Simple class used for aliasing
    private static class DummyClass {}

    @Test
    public void testAliasTypeName() throws Exception {
        // Arrange
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act
        ReadOptionsBuilder returned = builder.aliasTypeName(DummyClass.class, "dummy-alias");

        // Assert that the builder returns itself (fluent API)
        assertSame("aliasTypeName should return the same builder instance", builder, returned);

        // Use reflection to obtain the internal alias map
        Field mapField = ReadOptionsBuilder.class.getDeclaredField("typeAliases");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> aliasMap = (Map<String, String>) mapField.get(builder);

        // Verify that the alias was stored correctly
        assertNotNull("Alias map should not be null", aliasMap);
        assertEquals("Alias map should contain exactly one entry", 1, aliasMap.size());
        assertTrue("Alias map should contain the DummyClass name as a key",
                aliasMap.containsKey(DummyClass.class.getName()));
        assertEquals("Alias map should map the class name to the provided alias",
                "dummy-alias", aliasMap.get(DummyClass.class.getName()));
    }
}
