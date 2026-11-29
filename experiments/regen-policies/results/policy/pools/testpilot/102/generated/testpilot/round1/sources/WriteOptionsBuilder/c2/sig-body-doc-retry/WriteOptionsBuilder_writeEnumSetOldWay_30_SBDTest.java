package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_writeEnumSetOldWay_30_SBDTest {

    @Test
    public void testWriteEnumSetOldWay() {
        // Verify that enabling the flag via the builder is reflected in the built WriteOptions
        WriteOptionsBuilder builderTrue = new WriteOptionsBuilder();
        builderTrue.writeEnumSetOldWay(true);
        WriteOptions optionsTrue = builderTrue.build();

        // The WriteOptions class exposes the flag through a public accessor.
        // Use the accessor rather than reflection to avoid coupling to internal field names.
        assertTrue(
                "enumSetWrittenOldWay should be true when writeEnumSetOldWay(true) is called",
                optionsTrue.isEnumSetWrittenOldWay()
        );

        // Verify that disabling the flag via the builder is reflected in the built WriteOptions
        WriteOptionsBuilder builderFalse = new WriteOptionsBuilder();
        builderFalse.writeEnumSetOldWay(false);
        WriteOptions optionsFalse = builderFalse.build();

        assertFalse(
                "enumSetWrittenOldWay should be false when writeEnumSetOldWay(false) is called",
                optionsFalse.isEnumSetWrittenOldWay()
        );
    }
}
