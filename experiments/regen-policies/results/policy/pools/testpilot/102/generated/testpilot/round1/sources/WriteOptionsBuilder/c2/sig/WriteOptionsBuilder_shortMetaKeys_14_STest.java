package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_shortMetaKeys_14_STest {

    @Test
    public void testShortMetaKeys() {
        // default should be false
        WriteOptions defaultOptions = new WriteOptionsBuilder().build();
        assertFalse("Default shortMetaKeys should be false", defaultOptions.isShortMetaKeys());

        // explicitly enable short meta keys
        WriteOptions enabled = new WriteOptionsBuilder()
                .shortMetaKeys(true)
                .build();
        assertTrue("shortMetaKeys(true) should enable short meta keys", enabled.isShortMetaKeys());

        // explicitly disable short meta keys
        WriteOptions disabled = new WriteOptionsBuilder()
                .shortMetaKeys(false)
                .build();
        assertFalse("shortMetaKeys(false) should disable short meta keys", disabled.isShortMetaKeys());

        // overriding previous setting – last call wins
        WriteOptions overridden = new WriteOptionsBuilder()
                .shortMetaKeys(false)   // first set to false
                .shortMetaKeys(true)    // then set to true
                .build();
        assertTrue("The last shortMetaKeys call should win (true)", overridden.isShortMetaKeys());
    }
}
