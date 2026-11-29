package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_shortMetaKeys_13_SBDTest {

    @Test
    public void testShortMetaKeys() {
        // true case
        WriteOptions optionsTrue = new WriteOptionsBuilder()
                .shortMetaKeys(true)
                .build();
        assertTrue("shortMetaKeys should be true when set to true", optionsTrue.isShortMetaKeys());

        // false case
        WriteOptions optionsFalse = new WriteOptionsBuilder()
                .shortMetaKeys(false)
                .build();
        assertFalse("shortMetaKeys should be false when set to false", optionsFalse.isShortMetaKeys());
    }
}
