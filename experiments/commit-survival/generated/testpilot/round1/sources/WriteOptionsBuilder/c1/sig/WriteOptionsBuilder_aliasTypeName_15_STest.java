package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link WriteOptionsBuilder#aliasTypeName(Class, String)}.
 */
public class WriteOptionsBuilder_aliasTypeName_15_STest {

    /** Simple class used for alias registration. */
    private static class SampleClass {}

    @Test
    public void testAliasTypeName() {
        // Arrange – create a builder and register an alias for SampleClass
        WriteOptionsBuilder builder = WriteOptionsBuilder.newBuilder()
                .aliasTypeName(SampleClass.class, "SampleAlias");

        // Act – build the WriteOptions instance
        WriteOptions options = builder.build();

        // Assert – the alias map contains the expected entry
        assertNotNull("WriteOptions should not be null", options);
        assertThat("Alias map should contain the registered alias",
                options.getAliasMap(),
                Matchers.hasEntry("SampleAlias", SampleClass.class));
    }
}
