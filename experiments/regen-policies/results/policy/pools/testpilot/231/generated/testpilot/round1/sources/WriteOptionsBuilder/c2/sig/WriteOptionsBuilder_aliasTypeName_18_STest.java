package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_aliasTypeName_18_STest {

    // Simple POJO used for the alias test
    public static class Sample {
        public int value = 42;
    }

    @Test
    public void testAliasTypeName() {
        // Build WriteOptions with an alias for the Sample class
        WriteOptions options = WriteOptionsBuilder.builder()
                .aliasTypeName(Sample.class, "MySampleAlias")
                .build();

        // Verify that the alias map inside the built options contains the expected entry
        assertNotNull("WriteOptions should not be null", options);
        assertNotNull("Alias map should be initialized", options.getAliasMap());
        assertTrue("Alias map should contain the Sample class",
                options.getAliasMap().containsKey(Sample.class));
        assertEquals("Alias for Sample class should match the supplied value",
                "MySampleAlias", options.getAliasMap().get(Sample.class));
    }
}
