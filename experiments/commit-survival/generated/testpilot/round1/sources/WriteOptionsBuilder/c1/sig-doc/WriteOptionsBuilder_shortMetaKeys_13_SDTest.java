package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_shortMetaKeys_13_SDTest {

    @Test
    public void testShortMetaKeys() {
        // Verify that enabling short meta‑keys results in a WriteOptions instance
        // with the flag set to true.
        WriteOptionsBuilder builderTrue = new WriteOptionsBuilder();
        WriteOptions optionsTrue = builderTrue.shortMetaKeys(true).build();
        assertTrue("shortMetaKeys(true) should enable short meta‑keys", optionsTrue.isShortMetaKeys());

        // Verify that disabling short meta‑keys results in a WriteOptions instance
        // with the flag set to false.
        WriteOptionsBuilder builderFalse = new WriteOptionsBuilder();
        WriteOptions optionsFalse = builderFalse.shortMetaKeys(false).build();
        assertFalse("shortMetaKeys(false) should disable short meta‑keys", optionsFalse.isShortMetaKeys());
    }
}
