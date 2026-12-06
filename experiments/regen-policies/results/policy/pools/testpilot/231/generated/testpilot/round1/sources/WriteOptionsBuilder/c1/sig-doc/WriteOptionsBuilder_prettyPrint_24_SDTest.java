package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_prettyPrint_24_SDTest {

    @Test
    public void testPrettyPrint() {
        // Verify that enabling pretty‑print results in a WriteOptions instance reporting true
        WriteOptionsBuilder builderTrue = new WriteOptionsBuilder();
        WriteOptions optsTrue = builderTrue.prettyPrint(true).build();
        assertTrue("prettyPrint(true) should enable pretty printing", optsTrue.isPrettyPrint());

        // Verify that disabling pretty‑print results in a WriteOptions instance reporting false
        WriteOptionsBuilder builderFalse = new WriteOptionsBuilder();
        WriteOptions optsFalse = builderFalse.prettyPrint(false).build();
        assertFalse("prettyPrint(false) should disable pretty printing", optsFalse.isPrettyPrint());
    }
}
