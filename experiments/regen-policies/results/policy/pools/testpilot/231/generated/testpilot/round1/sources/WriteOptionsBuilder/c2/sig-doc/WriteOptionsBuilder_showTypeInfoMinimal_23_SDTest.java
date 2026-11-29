package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_showTypeInfoMinimal_23_SDTest {

    @Test
    public void testShowTypeInfoMinimal() {
        // Default builder – should NOT be MINIMAL
        WriteOptionsBuilder defaultBuilder = new WriteOptionsBuilder();
        WriteOptions defaultOptions = defaultBuilder.build();
        assertNotEquals("Default type info should not be MINIMAL",
                WriteOptions.TypeInfo.MINIMAL, defaultOptions.getTypeInfo());

        // Builder after invoking showTypeInfoMinimal – should be MINIMAL
        WriteOptionsBuilder minimalBuilder = new WriteOptionsBuilder();
        // verify fluent return (optional but harmless)
        WriteOptionsBuilder returned = minimalBuilder.showTypeInfoMinimal();
        assertSame("showTypeInfoMinimal should return the same builder instance",
                minimalBuilder, returned);

        WriteOptions minimalOptions = minimalBuilder.build();
        assertEquals("showTypeInfoMinimal must set typeInfo to MINIMAL",
                WriteOptions.TypeInfo.MINIMAL, minimalOptions.getTypeInfo());
    }
}
