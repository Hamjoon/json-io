package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.JsonIo;
import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_writeLongsAsStrings_23_SDUTest {

    @Test
    public void testWriteLongsAsStrings() {
        long testValue = 123456789012345L;

        // When writeLongsAsStrings is true, the long should be emitted as a JSON string (quoted)
        WriteOptions optionsAsString = new WriteOptionsBuilder()
                .writeLongsAsStrings(true)
                .build();
        String jsonAsString = JsonIo.toJson(testValue, optionsAsString);
        assertEquals("\"" + testValue + "\"", jsonAsString);

        // When writeLongsAsStrings is false, the long should be emitted as a native JSON number
        WriteOptions optionsAsNumber = new WriteOptionsBuilder()
                .writeLongsAsStrings(false)
                .build();
        String jsonAsNumber = JsonIo.toJson(testValue, optionsAsNumber);
        assertEquals(Long.toString(testValue), jsonAsNumber);
    }
}
