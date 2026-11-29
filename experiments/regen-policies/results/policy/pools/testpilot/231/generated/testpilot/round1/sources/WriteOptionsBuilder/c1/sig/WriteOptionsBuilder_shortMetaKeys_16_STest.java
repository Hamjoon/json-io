package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_shortMetaKeys_16_STest {

    @Test
    public void testShortMetaKeys() {
        // When shortMetaKeys is set to true, the built WriteOptions should reflect that.
        WriteOptionsBuilder builderTrue = new WriteOptionsBuilder();
        WriteOptions optionsTrue = builderTrue.shortMetaKeys(true).build();
        assertTrue("shortMetaKeys should be true when set to true", optionsTrue.isShortMetaKeys());

        // When shortMetaKeys is set to false, the built WriteOptions should reflect that.
        WriteOptionsBuilder builderFalse = new WriteOptionsBuilder();
        WriteOptions optionsFalse = builderFalse.shortMetaKeys(false).build();
        assertFalse("shortMetaKeys should be false when set to false", optionsFalse.isShortMetaKeys());

        // Verify that the default value (without explicit setting) is false.
        WriteOptionsBuilder builderDefault = new WriteOptionsBuilder();
        WriteOptions optionsDefault = builderDefault.build();
        assertFalse("shortMetaKeys should be false by default", optionsDefault.isShortMetaKeys());
    }
}
