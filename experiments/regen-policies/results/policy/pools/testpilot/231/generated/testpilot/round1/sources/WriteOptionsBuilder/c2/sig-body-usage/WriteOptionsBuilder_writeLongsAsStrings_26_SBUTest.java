package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

public class WriteOptionsBuilder_writeLongsAsStrings_26_SBUTest {

    @Test
    public void testWriteLongsAsStrings() throws Exception {
        // case 1: enable the option
        WriteOptions enabled = new WriteOptionsBuilder()
                .writeLongsAsStrings(true)
                .build();

        Field fEnabled = enabled.getClass().getDeclaredField("writeLongsAsStrings");
        fEnabled.setAccessible(true);
        assertTrue("writeLongsAsStrings should be true when enabled", (Boolean) fEnabled.get(enabled));

        // case 2: disable the option (default is false, but we set it explicitly)
        WriteOptions disabled = new WriteOptionsBuilder()
                .writeLongsAsStrings(false)
                .build();

        Field fDisabled = disabled.getClass().getDeclaredField("writeLongsAsStrings");
        fDisabled.setAccessible(true);
        assertFalse("writeLongsAsStrings should be false when disabled", (Boolean) fDisabled.get(disabled));
    }
}
