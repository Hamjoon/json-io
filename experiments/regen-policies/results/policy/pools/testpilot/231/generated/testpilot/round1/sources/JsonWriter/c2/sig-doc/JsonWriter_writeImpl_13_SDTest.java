package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import java.io.StringWriter;
import java.io.IOException;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class JsonWriter_writeImpl_13_SDTest {

    /** Simple POJO used for serialization tests. */
    public static class Simple {
        public int x = 5;
    }

    @Test
    public void testWriteImpl() throws IOException {
        // Prepare a writer that captures the JSON output.
        StringWriter stringWriter = new StringWriter();
        JsonWriter jsonWriter = new JsonWriter(stringWriter);

        // Serialize with type information.
        Simple withType = new Simple();
        jsonWriter.writeImpl(withType, true);
        String jsonWithType = stringWriter.toString();

        // Verify that the output contains the @type tag and the field value.
        assertThat("JSON should contain the @type attribute when showType=true",
                jsonWithType, both(containsString("@type"))
                                 .and(containsString("Simple"))
                                 .and(containsString("\"x\":5")));

        // Reset the underlying StringWriter for the next test.
        stringWriter.getBuffer().setLength(0);

        // Serialize without type information.
        Simple withoutType = new Simple();
        jsonWriter.writeImpl(withoutType, false);
        String jsonWithoutType = stringWriter.toString();

        // Verify that the output does NOT contain the @type tag but still contains the field.
        assertThat("JSON should NOT contain the @type attribute when showType=false",
                jsonWithoutType, not(containsString("@type")));
        assertThat("JSON should still contain the field value",
                jsonWithoutType, containsString("\"x\":5"));
    }
}
