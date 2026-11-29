package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class WriteOptionsBuilder_shortMetaKeys_13_SBDTest {

    @Test
    public void testShortMetaKeys() throws Exception {
        // true case
        WriteOptions optionsTrue = new WriteOptionsBuilder()
                .shortMetaKeys(true)
                .build();
        assertTrue("shortMetaKeys should be true when set to true", getShortMetaKeys(optionsTrue));

        // false case
        WriteOptions optionsFalse = new WriteOptionsBuilder()
                .shortMetaKeys(false)
                .build();
        assertFalse("shortMetaKeys should be false when set to false", getShortMetaKeys(optionsFalse));
    }

    // Helper to read the private shortMetaKeys field from WriteOptions
    private static boolean getShortMetaKeys(WriteOptions options) throws Exception {
        Field f = WriteOptions.class.getDeclaredField("shortMetaKeys");
        f.setAccessible(true);
        return f.getBoolean(options);
    }
}
