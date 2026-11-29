package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_allowNanAndInfinity_29_STest {

    @Test
    public void testAllowNanAndInfinity() {
        // When the flag is set to true the built WriteOptions must reflect that
        WriteOptions optsTrue = WriteOptionsBuilder.builder()
                .allowNanAndInfinity(true)
                .build();
        assertTrue("allowNanAndInfinity should be true when set to true", optsTrue.isAllowNanAndInfinity());

        // When the flag is set to false the built WriteOptions must reflect that
        WriteOptions optsFalse = WriteOptionsBuilder.builder()
                .allowNanAndInfinity(false)
                .build();
        assertFalse("allowNanAndInfinity should be false when set to false", optsFalse.isAllowNanAndInfinity());
    }
}
