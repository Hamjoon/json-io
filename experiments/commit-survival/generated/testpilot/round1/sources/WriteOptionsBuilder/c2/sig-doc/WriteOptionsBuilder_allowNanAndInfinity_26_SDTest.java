package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_allowNanAndInfinity_26_SDTest {

    @Test
    public void testAllowNanAndInfinity() {
        // When the flag is set to true, the built WriteOptions must report true
        WriteOptions optionsTrue = WriteOptionsBuilder.builder()
                .allowNanAndInfinity(true)
                .build();
        assertTrue("allowNanAndInfinity(true) should result in true flag", optionsTrue.isAllowNanAndInfinity());

        // When the flag is set to false, the built WriteOptions must report false
        WriteOptions optionsFalse = WriteOptionsBuilder.builder()
                .allowNanAndInfinity(false)
                .build();
        assertFalse("allowNanAndInfinity(false) should result in false flag", optionsFalse.isAllowNanAndInfinity());
    }
}
