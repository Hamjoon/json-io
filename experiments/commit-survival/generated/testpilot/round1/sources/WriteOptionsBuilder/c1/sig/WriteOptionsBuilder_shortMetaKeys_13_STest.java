package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_shortMetaKeys_13_STest {

    @Test
    public void testShortMetaKeys() {
        // Verify that the builder returns itself for method chaining
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        WriteOptionsBuilder returned = builder.shortMetaKeys(true);
        assertSame("shortMetaKeys should return the same builder instance", builder, returned);

        // Build the options and verify the flag is set to true
        WriteOptions optsTrue = builder.build();
        assertTrue("shortMetaKeys flag should be true when set to true", optsTrue.isShortMetaKeys());

        // Reset with false and verify the flag is false
        WriteOptionsBuilder builder2 = new WriteOptionsBuilder();
        builder2.shortMetaKeys(false);
        WriteOptions optsFalse = builder2.build();
        assertFalse("shortMetaKeys flag should be false when set to false", optsFalse.isShortMetaKeys());
    }
}
