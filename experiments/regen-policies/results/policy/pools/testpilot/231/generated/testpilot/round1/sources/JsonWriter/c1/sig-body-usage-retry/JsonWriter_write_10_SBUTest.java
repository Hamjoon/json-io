package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Accessor;
import com.cedarsoftware.io.JsonValue;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.util.Collections;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link JsonWriter#write(Object)} covering the default type‑metadata
 * inclusion and the {@code neverShowType} option.
 */
public class JsonWriter_write_10_SBUTest {

    /** Simple POJO used for serialization tests. */
    public static class Simple {
        public int x = 5;
        public String y = "test";
    }

    @Test
    public void testWrite() throws Exception {
        // -----------------------------------------------------------------
        // 1. Default behaviour – type information should be emitted.
        // -----------------------------------------------------------------
        ByteArrayOutputStream defaultOut = new ByteArrayOutputStream();
        JsonWriter defaultWriter = new JsonWriter(defaultOut); // uses default WriteOptions
        Simple defaultObj = new Simple();
        defaultWriter.write(defaultObj);
        String defaultJson = defaultOut.toString(StandardCharsets.UTF_8.name());

        // The JSON should contain the @type field (type metadata) and the values.
        assertThat("Default JSON should contain type metadata", defaultJson,
                Matchers.containsString("@type"));
        assertThat("Default JSON should contain field x", defaultJson,
                Matchers.containsString("\"x\":5"));
        assertThat("Default JSON should contain field y", defaultJson,
                Matchers.containsString("\"y\":\"test\""));

        // -----------------------------------------------------------------
        // 2. neverShowType option – type information must be omitted.
        // -----------------------------------------------------------------
        WriteOptions neverShowOptions = new WriteOptionsBuilder()
                .showTypeInfo(false)               // configure to suppress @type
                .build();

        ByteArrayOutputStream neverShowOut = new ByteArrayOutputStream();
        JsonWriter neverShowWriter = new JsonWriter(neverShowOut, neverShowOptions);
        Simple neverShowObj = new Simple();
        neverShowWriter.write(neverShowObj);
        String neverShowJson = neverShowOut.toString(StandardCharsets.UTF_8.name());

        // The JSON must NOT contain the @type field but still contain the data.
        assertThat("JSON with neverShowType should NOT contain type metadata", neverShowJson,
                Matchers.not(Matchers.containsString("@type")));
        assertThat("JSON with neverShowType should contain field x", neverShowJson,
                Matchers.containsString("\"x\":5"));
        assertThat("JSON with neverShowType should contain field y", neverShowJson,
                Matchers.containsString("\"y\":\"test\""));
    }
}
