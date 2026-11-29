package com.cedarsoftware.io;

import com.cedarsoftware.util.io.JsonIo;
import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_writeLongsAsStrings_23_SDUTest {

    @Test
    public void testWriteLongsAsStrings() {
        // When writeLongsAsStrings is true, a Long value should be rendered as a JSON string (quoted)
        WriteOptions optsAsString = new WriteOptionsBuilder()
                .writeLongsAsStrings(true)
                .build();
        String jsonAsString = JsonIo.toJson(123L, optsAsString);
        assertEquals("\"123\"", jsonAsString);

        // When writeLongsAsStrings is false, a Long value should be rendered as a native JSON number
        WriteOptions optsAsNumber = new WriteOptionsBuilder()
                .writeLongsAsStrings(false)
                .build();
        String jsonAsNumber = JsonIo.toJson(123L, optsAsNumber);
        assertEquals("123", jsonAsNumber);
    }
}
