package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_showTypeInfoAlways_19_SBTest {

    @Test
    public void testShowTypeInfoAlways() {
        // Arrange: create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act: enable the "always" type‑info flag and build the options object
        WriteOptions options = builder.showTypeInfoAlways().build();

        // Assert: the ShowType returned by the options must be ALWAYS
        WriteOptions.ShowType actual = options.getShowTypeInfo();
        assertEquals("showTypeInfo should be set to ALWAYS after calling showTypeInfoAlways()",
                WriteOptions.ShowType.ALWAYS, actual);
    }
}
