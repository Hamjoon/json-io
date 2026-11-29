package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import java.lang.reflect.Field;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_aliasTypeName_38_SBDTest {

    @Test
    public void testAliasTypeName() {
        // Arrange: create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: add an alias and capture the returned builder for chaining verification
        ReadOptionsBuilder returned = builder.aliasTypeName("java.util.ArrayList", "Array");

        // Assert: the method should return the same builder instance (fluent API)
        assertSame("aliasTypeName should return the same builder for chaining", builder, returned);

        // Build the ReadOptions to inspect the internal alias map
        ReadOptions options = builder.build();
        assertNotNull("ReadOptions should not be null after build()", options);

        // Retrieve the alias map from the built options via reflection
        Map<String, String> aliasMap = null;
        try {
            Field aliasMapField = ReadOptions.class.getDeclaredField("aliasMap");
            aliasMapField.setAccessible(true);
            //noinspection unchecked
            aliasMap = (Map<String, String>) aliasMapField.get(options);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Unable to access aliasMap field in ReadOptions: " + e);
        }

        assertNotNull("Alias map should be present in ReadOptions", aliasMap);

        // Verify that the alias was correctly registered: alias -> type name
        assertEquals("Alias should map to the original type name",
                "java.util.ArrayList", aliasMap.get("Array"));
    }
}
