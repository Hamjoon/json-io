package com.cedarsoftware.io;

import com.cedarsoftware.util.io.JsonWriter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Test for {@link WriteOptionsBuilder#aliasTypeName(Class, String)}.
 */
public class WriteOptionsBuilder_aliasTypeName_18_SDTest {

    /** Simple POJO used for serialization. */
    public static class Sample {
        public int x = 42;
    }

    @Test
    public void testAliasTypeName() {
        // Build WriteOptions with an alias for Sample.class
        WriteOptions options = new WriteOptionsBuilder()
                .aliasTypeName(Sample.class, "S")
                .build();

        // Serialize an instance of Sample using the options
        String json = JsonWriter.objectToJson(new Sample(), options);

        // The JSON output should contain the alias ("S") as the @type value,
        // not the fully‑qualified class name.
        assertThat(json, Matchers.containsString("\"@type\":\"S\""));
        // Also verify that the field value is present to ensure normal serialization works.
        assertThat(json, Matchers.containsString("\"x\":42"));
    }
}
