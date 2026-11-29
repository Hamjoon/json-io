package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.JsonReader;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_integerTypeLong_25_STest {

    @Test
    public void testIntegerTypeLong() {
        // Build a ReadOptions instance with integerTypeLong() enabled
        ReadOptions options = new ReadOptionsBuilder()
                .integerTypeLong()
                .build();

        // Verify that the options object was created
        assertNotNull("ReadOptions should not be null", options);

        // Deserialize a JSON integer and verify that the resulting Java object is a Long
        Object result = JsonReader.read("123", options);
        assertTrue("Result should be an instance of Long when integerTypeLong() is used", result instanceof Long);
        assertEquals("Result value should be the expected Long value", Long.valueOf(123L), result);
    }
}
