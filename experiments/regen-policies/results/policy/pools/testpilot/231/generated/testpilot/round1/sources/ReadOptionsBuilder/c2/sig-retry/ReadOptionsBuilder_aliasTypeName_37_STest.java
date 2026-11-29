package com.cedarsoftware.io;

import org.junit.Test;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_aliasTypeName_37_STest {

    // Simple test class to use as a type for aliasing
    private static class SampleType {}

    @Test
    public void testAliasTypeName() throws Exception {
        // Arrange – create a builder and register an alias for SampleType
        ReadOptionsBuilder builder = new ReadOptionsBuilder()
                .aliasTypeName(SampleType.class, "sample-alias");

        // Act – deserialize a JSON payload that uses the alias
        String json = "{\"@type\":\"sample-alias\"}";
        Object result = JsonIo.read(json, builder.build());

        // Assert – the deserialized object should be an instance of SampleType
        assertNotNull("Deserialization should not return null", result);
        assertTrue("Result should be an instance of SampleType", result instanceof SampleType);
    }
}
