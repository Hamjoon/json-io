package com.cedarsoftware.io;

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
        WriteOptionsBuilder builder = new WriteOptionsBuilder()
                .aliasTypeName(SampleClass.class, "SampleAlias");

        // Act – build the WriteOptions instance
        WriteOptions options = builder.build();

        // Serialize an instance of SampleClass using the options
        String json = JsonWriter.objectToJson(new SampleClass(), options);

        // Assert – the JSON contains the registered alias type name
        assertNotNull("JSON output should not be null", json);
        assertThat("Serialized JSON should contain the alias type name",
                json, Matchers.containsString("\"@type\":\"SampleAlias\""));
    }
}
