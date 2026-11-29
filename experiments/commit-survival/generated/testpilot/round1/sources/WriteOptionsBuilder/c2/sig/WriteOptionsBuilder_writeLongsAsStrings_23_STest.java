package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_writeLongsAsStrings_23_STest {

    @Test
    public void testWriteLongsAsStrings() throws Exception {
        // Arrange – create a builder and enable the writeLongsAsStrings flag
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        builder.writeLongsAsStrings(true);

        // Act – build the WriteOptions instance
        Object writeOptions = builder.build();   // the concrete type is WriteOptions, but we keep it generic

        // Assert – the internal flag must be true
        // Prefer a public accessor if it exists; otherwise fall back to reflection.
        boolean flagValue;
        try {
            // Most recent versions expose a getter named isWriteLongsAsStrings()
            flagValue = (boolean) writeOptions.getClass()
                    .getMethod("isWriteLongsAsStrings")
                    .invoke(writeOptions);
        } catch (NoSuchMethodException e) {
            // Private field fallback
            Field f = writeOptions.getClass().getDeclaredField("writeLongsAsStrings");
            f.setAccessible(true);
            flagValue = (Boolean) f.get(writeOptions);
        }

        assertTrue("writeLongsAsStrings flag should be true after calling writeLongsAsStrings(true)", flagValue);
    }
}
