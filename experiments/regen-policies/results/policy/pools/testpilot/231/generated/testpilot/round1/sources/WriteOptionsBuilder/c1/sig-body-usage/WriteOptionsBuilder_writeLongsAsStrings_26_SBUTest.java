package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link WriteOptionsBuilder#writeLongsAsStrings(boolean)}.
 */
public class WriteOptionsBuilder_writeLongsAsStrings_26_SBUTest {

    @Test
    public void testWriteLongsAsStrings() throws Exception {
        // true case
        WriteOptions optsTrue = new WriteOptionsBuilder()
                .writeLongsAsStrings(true)
                .build();

        Field fTrue = WriteOptions.class.getDeclaredField("writeLongsAsStrings");
        fTrue.setAccessible(true);
        assertTrue("writeLongsAsStrings should be true when set to true", fTrue.getBoolean(optsTrue));

        // false case
        WriteOptions optsFalse = new WriteOptionsBuilder()
                .writeLongsAsStrings(false)
                .build();

        Field fFalse = WriteOptions.class.getDeclaredField("writeLongsAsStrings");
        fFalse.setAccessible(true);
        assertFalse("writeLongsAsStrings should be false when set to false", fFalse.getBoolean(optsFalse));
    }
}
