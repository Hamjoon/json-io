package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.StringWriter;

/**
 * Tests for {@link JsonWriter#writeImpl(Object, boolean)}.
 */
public class JsonWriter_writeImpl_13_SDTest {

    /** Simple POJO used for serialization tests. */
    public static class Sample {
        public int x = 5;
    }

    @Test
    public void testWriteImpl() throws Exception {
        // -------------------------------------------------
        // 1) Serialize with type information (showType = true)
        // -------------------------------------------------
        StringWriter swWithType = new StringWriter();
        JsonWriter writerWithType = new JsonWriter(swWithType);
        Sample sample = new Sample();

        // invoke the method under test
        writerWithType.writeImpl(sample, true);
        writerWithType.flush();

        String jsonWithType = swWithType.toString();

        // The output must contain the @type field with the fully‑qualified class name
        assertThat(jsonWithType,
                Matchers.containsString("\"@type\":\"" + Sample.class.getName() + "\""));
        // The regular property must also be present
        assertThat(jsonWithType, Matchers.containsString("\"x\":5"));

        // -------------------------------------------------
        // 2) Serialize without type information (showType = false)
        // -------------------------------------------------
        StringWriter swWithoutType = new StringWriter();
        JsonWriter writerWithoutType = new JsonWriter(swWithoutType);

        writerWithoutType.writeImpl(sample, false);
        writerWithoutType.flush();

        String jsonWithoutType = swWithoutType.toString();

        // No @type field should be emitted
        assertThat(jsonWithoutType, Matchers.not(Matchers.containsString("@type")));
        // The property must still be present
        assertThat(jsonWithoutType, Matchers.containsString("\"x\":5"));
    }
}
