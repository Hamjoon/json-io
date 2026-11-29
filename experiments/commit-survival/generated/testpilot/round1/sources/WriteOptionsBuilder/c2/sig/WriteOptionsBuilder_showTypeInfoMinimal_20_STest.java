package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_showTypeInfoMinimal_20_STest {

    @Test
    public void testShowTypeInfoMinimal() {
        // Arrange: create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act: enable the minimal type‑info setting and build the options
        builder.showTypeInfoMinimal();
        WriteOptions options = builder.build();

        // Assert: the resulting WriteOptions must report the MINIMAL type‑info mode
        assertEquals("TypeInfo should be set to MINIMAL",
                WriteOptions.TypeInfo.MINIMAL,
                options.getTypeInfo());

        // Additionally verify that the other mutually exclusive flags are not set
        assertFalse("showTypeInfoAll should be false when minimal is selected",
                options.isShowTypeInfoAll());
        assertFalse("showTypeInfoNever should be false when minimal is selected",
                options.isShowTypeInfoNever());
    }
}
