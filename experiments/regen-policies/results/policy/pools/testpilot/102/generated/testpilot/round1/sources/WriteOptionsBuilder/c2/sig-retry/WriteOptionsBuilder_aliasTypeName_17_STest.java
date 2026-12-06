package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import java.lang.reflect.Field;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_aliasTypeName_17_STest {

    @Test
    public void testAliasTypeName() throws Exception {
        // Arrange: create a builder and define an alias for a fully‑qualified type name
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        String originalType = "com.example.MyClass";
        String alias = "MyAlias";

        // Act: register the alias and build the WriteOptions instance
        builder.aliasTypeName(originalType, alias);
        WriteOptions options = builder.build();

        // Assert: the resulting WriteOptions must contain the alias mapping
        assertNotNull("WriteOptions should not be null", options);

        // WriteOptions does not expose the alias map via a public getter, so we obtain it via reflection
        Map<String, String> typeAliases = getTypeAliasesViaReflection(options);
        assertNotNull("Type alias map should not be null", typeAliases);
        assertEquals("Alias should be stored correctly", alias, typeAliases.get(originalType));
    }

    @SuppressWarnings("unchecked")
    private static Map<String, String> getTypeAliasesViaReflection(WriteOptions options) throws Exception {
        Field field = WriteOptions.class.getDeclaredField("typeAliases");
        field.setAccessible(true);
        return (Map<String, String>) field.get(options);
    }
}
