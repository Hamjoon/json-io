package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

public class WriteOptionsBuilder_writeLongsAsStrings_24_STest {

    @Test
    public void testWriteLongsAsStrings() throws Exception {
        // Verify that the builder returns itself (fluent API)
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        assertSame("writeLongsAsStrings should return the same builder instance",
                builder, builder.writeLongsAsStrings(true));

        // Build options with writeLongsAsStrings set to true
        WriteOptions optsTrue = builder.writeLongsAsStrings(true).build();
        Field field = optsTrue.getClass().getDeclaredField("writeLongsAsStrings");
        field.setAccessible(true);
        assertTrue("writeLongsAsStrings flag should be true when set to true",
                (Boolean) field.get(optsTrue));

        // Build options with writeLongsAsStrings set to false
        WriteOptions optsFalse = new WriteOptionsBuilder()
                .writeLongsAsStrings(false)
                .build();
        Field fieldFalse = optsFalse.getClass().getDeclaredField("writeLongsAsStrings");
        fieldFalse.setAccessible(true);
        assertFalse("writeLongsAsStrings flag should be false when set to false",
                (Boolean) fieldFalse.get(optsFalse));
    }
}
