package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.JsonIo;
import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_writeLongsAsStrings_23_SDUTest {

    @Test
    public void testWriteLongsAsStrings() {
        long testValue = 123456789012345L;

        // When writeLongsAsStrings is true, JsonIo wraps the long in a type‑metadata object
        // and stores the numeric value as a JSON string.
        WriteOptions optionsAsString = new WriteOptionsBuilder()
                .writeLongsAsStrings(true)
                .build();
        String jsonAsString = JsonIo.toJson(testValue, optionsAsString);
        String expectedString = "{\"@type\":\"Long\",\"value\":\"" + testValue + "\"}";
        assertEquals(expectedString, jsonAsString);

        // When writeLongsAsStrings is false, the long is emitted as a native JSON number.
        WriteOptions optionsAsNumber = new WriteOptionsBuilder()
                .writeLongsAsStrings(false)
                .build();
        String jsonAsNumber = JsonIo.toJson(testValue, optionsAsNumber);
        assertEquals(Long.toString(testValue), jsonAsNumber);
    }
}
