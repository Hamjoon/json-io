package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_failOnUnknownType_30_STest {

    @Test
    public void testFailOnUnknownType() {
        // When the flag is set to true the built ReadOptions must report true
        ReadOptionsBuilder builderTrue = new ReadOptionsBuilder();
        ReadOptions optionsTrue = builderTrue.failOnUnknownType(true).build();
        assertTrue("failOnUnknownType(true) should result in options.isFailOnUnknownType() == true",
                optionsTrue.isFailOnUnknownType());

        // When the flag is set to false the built ReadOptions must report false
        ReadOptionsBuilder builderFalse = new ReadOptionsBuilder();
        ReadOptions optionsFalse = builderFalse.failOnUnknownType(false).build();
        assertFalse("failOnUnknownType(false) should result in options.isFailOnUnknownType() == false",
                optionsFalse.isFailOnUnknownType());
    }
}
