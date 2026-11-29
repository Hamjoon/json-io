package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_shortMetaKeys_13_SDTest {

    @Test
    public void testShortMetaKeys() {
        // ----- test with shortMetaKeys set to true -----
        WriteOptionsBuilder builderTrue = new WriteOptionsBuilder().shortMetaKeys(true);
        WriteOptions optionsTrue = builderTrue.build();

        // Use the public accessor (the API provides a getter for this flag)
        assertTrue(
                "shortMetaKeys should be true after calling shortMetaKeys(true)",
                optionsTrue.shortMetaKeys()
        );

        // ----- test with shortMetaKeys set to false -----
        WriteOptionsBuilder builderFalse = new WriteOptionsBuilder().shortMetaKeys(false);
        WriteOptions optionsFalse = builderFalse.build();

        assertFalse(
                "shortMetaKeys should be false after calling shortMetaKeys(false)",
                optionsFalse.shortMetaKeys()
        );
    }
}
