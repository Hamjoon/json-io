package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.DefaultWriteOptions;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_writeEnumAsJsonObject_28_SBTest {

    @Test
    public void testWriteEnumAsJsonObject() {
        // Test with writePublicFieldsOnly = true
        WriteOptionsBuilder builderTrue = new WriteOptionsBuilder();
        WriteOptions optionsTrue = builderTrue.writeEnumAsJsonObject(true).build();

        assertTrue("enumPublicFieldsOnly should be true when writeEnumAsJsonObject(true) is called",
                optionsTrue.enumPublicFieldsOnly);
        assertSame("enumWriter should be set to DefaultWriteOptions.nullWriter",
                DefaultWriteOptions.nullWriter, optionsTrue.enumWriter);

        // Test with writePublicFieldsOnly = false
        WriteOptionsBuilder builderFalse = new WriteOptionsBuilder();
        WriteOptions optionsFalse = builderFalse.writeEnumAsJsonObject(false).build();

        assertFalse("enumPublicFieldsOnly should be false when writeEnumAsJsonObject(false) is called",
                optionsFalse.enumPublicFieldsOnly);
        assertSame("enumWriter should still be set to DefaultWriteOptions.nullWriter",
                DefaultWriteOptions.nullWriter, optionsFalse.enumWriter);
    }
}
