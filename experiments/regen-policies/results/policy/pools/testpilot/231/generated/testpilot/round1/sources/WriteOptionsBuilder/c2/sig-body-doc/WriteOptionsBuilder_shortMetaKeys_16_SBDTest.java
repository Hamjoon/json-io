package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_shortMetaKeys_16_SBDTest {

    @Test
    public void testShortMetaKeys() {
        // Verify that shortMetaKeys(true) enables short meta‑keys in the built options
        WriteOptionsBuilder builderTrue = new WriteOptionsBuilder();
        WriteOptionsBuilder returnedTrue = builderTrue.shortMetaKeys(true);
        // The method should return the same builder instance for fluent chaining
        assertSame("shortMetaKeys should return the same builder instance", builderTrue, returnedTrue);
        WriteOptions optionsTrue = builderTrue.build();
        assertTrue("shortMetaKeys(true) should set options.shortMetaKeys to true", optionsTrue.isShortMetaKeys());

        // Verify that shortMetaKeys(false) disables short meta‑keys in the built options
        WriteOptionsBuilder builderFalse = new WriteOptionsBuilder();
        WriteOptionsBuilder returnedFalse = builderFalse.shortMetaKeys(false);
        assertSame("shortMetaKeys should return the same builder instance", builderFalse, returnedFalse);
        WriteOptions optionsFalse = builderFalse.build();
        assertFalse("shortMetaKeys(false) should set options.shortMetaKeys to false", optionsFalse.isShortMetaKeys());
    }
}
