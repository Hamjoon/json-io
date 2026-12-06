package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_showTypeInfoNever_19_SBDTest {

    @Test
    public void testShowTypeInfoNever() {
        // Arrange – create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act – invoke the method under test and build the options object
        WriteOptions options = builder.showTypeInfoNever().build();

        // Assert – the ShowTypeInfo setting must be set to NEVER
        // The WriteOptions class exposes this via a getter, so we use it instead of reflection.
        WriteOptions.ShowType actual = options.getShowTypeInfo();

        assertEquals("showTypeInfo should be set to NEVER",
                WriteOptions.ShowType.NEVER, actual);
    }
}
