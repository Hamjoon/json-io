package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_showTypeInfoMinimal_20_SBDTest {

    @Test
    public void testShowTypeInfoMinimal() {
        // Arrange: create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act: enable minimal type info and build the options
        WriteOptions options = builder.showTypeInfoMinimal().build();

        // Assert: the ShowType enum should be set to MINIMAL
        assertEquals(
                "showTypeInfo should be MINIMAL after calling showTypeInfoMinimal()",
                WriteOptions.ShowType.MINIMAL,
                options.getShowTypeInfo()
        );
    }
}
