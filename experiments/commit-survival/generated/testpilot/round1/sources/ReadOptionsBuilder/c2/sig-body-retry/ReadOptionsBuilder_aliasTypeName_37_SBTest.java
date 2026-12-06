package com.cedarsoftware.io;

import com.cedarsoftware.util.io.JsonReader;
import com.cedarsoftware.util.io.ReadOptions;
import com.cedarsoftware.util.io.ReadOptionsBuilder;
import org.junit.Test;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_aliasTypeName_37_SBTest {

    // Simple POJO used for the alias test
    public static class TestClass {
        public int value;
    }

    @Test
    public void testAliasTypeName() {
        // JSON that uses the alias "MyAlias" instead of the fully‑qualified class name
        String json = "{\"@type\":\"MyAlias\",\"value\":42}";

        // Build the options, adding the alias mapping
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ReadOptionsBuilder returned = builder.aliasTypeName(TestClass.class.getName(), "MyAlias");

        // Verify the fluent API returns the same builder instance
        assertSame("aliasTypeName should return the same builder for chaining", builder, returned);

        // Build the ReadOptions object
        ReadOptions options = builder.build();

        // Read the JSON using the options that contain the alias mapping
        Object result = JsonReader.jsonToJava(json, options);

        // Verify the result is an instance of TestClass and the field was populated
        assertTrue("Result should be an instance of TestClass", result instanceof TestClass);
        TestClass tc = (TestClass) result;
        assertEquals("The 'value' field should be deserialized correctly", 42, tc.value);
    }
}
