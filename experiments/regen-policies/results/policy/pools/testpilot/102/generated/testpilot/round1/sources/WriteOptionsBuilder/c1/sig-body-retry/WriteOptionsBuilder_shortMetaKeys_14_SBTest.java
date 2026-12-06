package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_shortMetaKeys_14_SBTest {

    @Test
    public void testShortMetaKeys() {
        // Verify the default value (should be false)
        WriteOptions defaultOptions = new WriteOptionsBuilder().build();
        assertFalse("Default shortMetaKeys should be false", defaultOptions.isShortMetaKeys());

        // Explicitly enable short meta‑keys
        WriteOptions enabled = new WriteOptionsBuilder()
                .shortMetaKeys(true)
                .build();
        assertTrue("shortMetaKeys should be true after enabling", enabled.isShortMetaKeys());

        // Explicitly disable short meta‑keys
        WriteOptions disabled = new WriteOptionsBuilder()
                .shortMetaKeys(false)
                .build();
        assertFalse("shortMetaKeys should be false after disabling", disabled.isShortMetaKeys());
    }
}
