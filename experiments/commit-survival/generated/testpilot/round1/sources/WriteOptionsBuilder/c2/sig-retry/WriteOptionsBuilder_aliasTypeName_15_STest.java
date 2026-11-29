package com.cedarsoftware.io;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;

public class WriteOptionsBuilder_aliasTypeName_15_STest {

    // Simple POJO used for alias testing
    public static class Sample {}

    @Test
    public void testAliasTypeName() {
        // Arrange: create a builder and define an alias for Sample.class
        WriteOptionsBuilder builder = new WriteOptionsBuilder()
                .aliasTypeName(Sample.class, "sampleAlias");

        // Act: build the WriteOptions instance
        WriteOptions options = builder.build();

        // Assert: the alias map inside WriteOptions returns the expected alias
        Map<Class<?>, String> aliasMap = options.getAliasMap();
        assertEquals("sampleAlias", aliasMap.get(Sample.class));

        // Also verify that a type without an alias returns null
        assertNull(aliasMap.get(String.class));
    }
}
