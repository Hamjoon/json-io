package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_writeEnumAsJsonObject_29_SBDTest {

    @Test
    public void testWriteEnumAsJsonObject() {
        // Create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // First call with true
        builder.writeEnumAsJsonObject(true);

        // The builder holds a package‑private WriteOptions instance called "options"
        // because this test class is in the same package we can access it directly.
        WriteOptions optsTrue = builder.options;

        // Verify that the enum writer has been replaced with the null writer
        assertSame("enumWriter should be set to DefaultWriteOptions.nullWriter",
                DefaultWriteOptions.nullWriter, optsTrue.enumWriter);
        // Verify that the flag reflects the argument we passed
        assertTrue("enumPublicFieldsOnly should be true after writeEnumAsJsonObject(true)",
                optsTrue.enumPublicFieldsOnly);

        // Now call with false and verify the state changes accordingly
        builder.writeEnumAsJsonObject(false);
        WriteOptions optsFalse = builder.options;

        assertSame("enumWriter should still be DefaultWriteOptions.nullWriter after false call",
                DefaultWriteOptions.nullWriter, optsFalse.enumWriter);
        assertFalse("enumPublicFieldsOnly should be false after writeEnumAsJsonObject(false)",
                optsFalse.enumPublicFieldsOnly);
    }
}
