package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.JsonReader;
import java.util.List;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_integerTypeLong_26_STest {

    @Test
    public void testIntegerTypeLong() {
        // JSON containing a single integer value
        String json = "[123]";

        // Default reading (no integerTypeLong flag) should produce an Integer
        // Use default ReadOptions (no special flags) to obtain the standard behaviour.
        ReadOptions defaultOptions = new ReadOptionsBuilder().build();
        Object defaultResult = JsonReader.read(json, defaultOptions);
        assertTrue("Result should be a List", defaultResult instanceof List);
        Object defaultValue = ((List<?>) defaultResult).get(0);
        assertTrue("Default value should be an Integer", defaultValue instanceof Integer);
        assertEquals(Integer.valueOf(123), defaultValue);

        // Build ReadOptions with integerTypeLong() enabled
        ReadOptions longOptions = new ReadOptionsBuilder()
                .integerTypeLong()
                .build();

        // Reading with the custom options should produce a Long
        Object longResult = JsonReader.read(json, longOptions);
        assertTrue("Result should be a List", longResult instanceof List);
        Object longValue = ((List<?>) longResult).get(0);
        assertTrue("Value should be a Long when integerTypeLong() is set", longValue instanceof Long);
        assertEquals(Long.valueOf(123L), longValue);
    }
}
