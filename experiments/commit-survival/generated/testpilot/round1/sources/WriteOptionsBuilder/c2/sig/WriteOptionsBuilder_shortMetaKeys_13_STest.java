package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_shortMetaKeys_13_STest {

    @Test
    public void testShortMetaKeys() {
        // Create a fresh builder and verify the default value (should be false)
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        WriteOptions defaultOptions = builder.build();
        assertFalse("Default shortMetaKeys should be false", defaultOptions.isShortMetaKeys());

        // Enable short meta‑keys and verify the builder returns itself (fluent API)
        WriteOptionsBuilder returned = builder.shortMetaKeys(true);
        assertSame("shortMetaKeys should return the same builder instance", builder, returned);

        // Verify that the option is now true
        WriteOptions enabledOptions = builder.build();
        assertTrue("shortMetaKeys should be true after enabling", enabledOptions.isShortMetaKeys());

        // Disable short meta‑keys again and verify the change is reflected
        builder.shortMetaKeys(false);
        WriteOptions disabledOptions = builder.build();
        assertFalse("shortMetaKeys should be false after disabling", disabledOptions.isShortMetaKeys());
    }
}
