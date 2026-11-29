package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;

/**
 * Tests for {@link ReadOptionsBuilder#aliasTypeName(String, String)}.
 */
public class ReadOptionsBuilder_aliasTypeName_38_STest {

    /** Simple class used for aliasing in the test. */
    public static class Dummy {}

    @Test
    public void testAliasTypeName() {
        // Arrange: create a builder and define an alias for Dummy
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        String alias = "MyAlias";
        String typeName = Dummy.class.getName();

        // Act: register the alias and build the options
        ReadOptionsBuilder returned = builder.aliasTypeName(alias, typeName);
        ReadOptions options = builder.build();

        // Assert: the builder returns itself for fluent usage
        assertSame("aliasTypeName should return the same builder instance for chaining", builder, returned);

        // Assert: the alias map inside the built ReadOptions contains the expected entry
        Map<String, String> aliasMap = options.getAliasMap();
        assertNotNull("Alias map should not be null", aliasMap);
        assertEquals("Alias map should contain the correct type name for the alias",
                typeName, aliasMap.get(alias));
    }
}
