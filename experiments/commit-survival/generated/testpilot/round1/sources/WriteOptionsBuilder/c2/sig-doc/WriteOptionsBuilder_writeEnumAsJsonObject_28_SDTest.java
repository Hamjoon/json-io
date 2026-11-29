package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_writeEnumAsJsonObject_28_SDTest {

    @Test
    public void testWriteEnumAsJsonObject() {
        // When the flag is true the resulting WriteOptions should report true
        WriteOptions optsTrue = WriteOptionsBuilder.builder()
                .writeEnumAsJsonObject(true)
                .build();
        assertTrue("writeEnumAsJsonObject(true) should enable the flag", optsTrue.isWriteEnumAsJsonObject());

        // When the flag is false the resulting WriteOptions should report false
        WriteOptions optsFalse = WriteOptionsBuilder.builder()
                .writeEnumAsJsonObject(false)
                .build();
        assertFalse("writeEnumAsJsonObject(false) should disable the flag", optsFalse.isWriteEnumAsJsonObject());
    }
}
