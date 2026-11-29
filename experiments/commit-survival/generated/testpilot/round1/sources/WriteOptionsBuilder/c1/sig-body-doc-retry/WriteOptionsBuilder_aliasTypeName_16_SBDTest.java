package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_aliasTypeName_16_SBDTest {

    @Test
    public void testAliasTypeName() throws Exception {
        // Arrange
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Use a real class that is guaranteed to be on the classpath.
        String typeName = java.util.ArrayList.class.getName(); // "java.util.ArrayList"
        String alias = "MyArrayList";

        // Act
        WriteOptionsBuilder returned = builder.aliasTypeName(typeName, alias);

        // Assert – the method should return the same builder (fluent API)
        assertSame("aliasTypeName should return the same builder instance for chaining", builder, returned);

        // Use reflection to obtain the internal alias map (named 'typeAliases' in json‑io)
        Field field = WriteOptionsBuilder.class.getDeclaredField("typeAliases");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> aliasMap = (Map<String, String>) field.get(builder);

        // Verify the map was created and contains the expected entry
        assertNotNull("Internal alias map should not be null after adding an alias", aliasMap);
        assertEquals("Alias map should contain the provided alias for the type name",
                alias, aliasMap.get(typeName));
    }
}
