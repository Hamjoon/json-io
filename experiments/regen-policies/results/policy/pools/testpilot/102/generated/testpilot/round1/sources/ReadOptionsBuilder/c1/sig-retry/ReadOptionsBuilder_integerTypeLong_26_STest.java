package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.JsonReader;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_integerTypeLong_26_STest {

    @Test
    public void testIntegerTypeLong() {
        // Build options that force integer values to be deserialized as Long
        ReadOptions options = new ReadOptionsBuilder()
                .integerTypeLong()
                .build();

        // JSON containing a simple integer value
        String json = "123";

        // With the custom options the result should be a Long
        Object longResult = JsonReader.jsonToJava(json, options);
        assertTrue("Result should be a Long when integerTypeLong() is set", longResult instanceof Long);
        assertEquals("Long value should match the JSON number", Long.valueOf(123L), longResult);

        // Without the custom option the default behaviour is to deserialize as Integer
        Object defaultResult = JsonReader.jsonToJava(json);
        assertTrue("Result should be an Integer by default", defaultResult instanceof Integer);
        assertEquals("Integer value should match the JSON number", Integer.valueOf(123), defaultResult);
    }
}
