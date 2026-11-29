package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_shortMetaKeys_14_STest {

    @Test
    public void testShortMetaKeys() {
        // Verify that shortMetaKeys(true) results in a WriteOptions with the flag set to true
        WriteOptionsBuilder builderTrue = new WriteOptionsBuilder();
        WriteOptions optsTrue = builderTrue.shortMetaKeys(true).build();
        assertTrue("shortMetaKeys should be true when set to true", optsTrue.isShortMetaKeys());

        // Verify that shortMetaKeys(false) results in a WriteOptions with the flag set to false
        WriteOptionsBuilder builderFalse = new WriteOptionsBuilder();
        WriteOptions optsFalse = builderFalse.shortMetaKeys(false).build();
        assertFalse("shortMetaKeys should be false when set to false", optsFalse.isShortMetaKeys());

        // Verify that the method returns the same builder instance (fluent API)
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        WriteOptionsBuilder returned = builder.shortMetaKeys(true);
        assertSame("shortMetaKeys should return the same builder instance for chaining", builder, returned);
    }
}
