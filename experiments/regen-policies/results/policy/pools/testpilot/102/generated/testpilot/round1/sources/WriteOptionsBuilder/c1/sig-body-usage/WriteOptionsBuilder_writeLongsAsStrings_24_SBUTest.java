package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class WriteOptionsBuilder_writeLongsAsStrings_24_SBUTest {

    @Test
    public void testWriteLongsAsStrings() throws Exception {
        // true case
        WriteOptions optsTrue = new WriteOptionsBuilder()
                .writeLongsAsStrings(true)
                .build();
        assertTrue("writeLongsAsStrings should be true when set to true",
                getWriteLongsAsStringsFlag(optsTrue));

        // false case
        WriteOptions optsFalse = new WriteOptionsBuilder()
                .writeLongsAsStrings(false)
                .build();
        assertFalse("writeLongsAsStrings should be false when set to false",
                getWriteLongsAsStringsFlag(optsFalse));
    }

    private boolean getWriteLongsAsStringsFlag(WriteOptions options) throws Exception {
        Field field = options.getClass().getDeclaredField("writeLongsAsStrings");
        field.setAccessible(true);
        return (Boolean) field.get(options);
    }
}
