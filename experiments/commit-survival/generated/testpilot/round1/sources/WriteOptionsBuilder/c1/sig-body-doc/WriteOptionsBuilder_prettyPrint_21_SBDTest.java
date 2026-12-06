package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_prettyPrint_21_SBDTest {

    @Test
    public void testPrettyPrint() throws Exception {
        // prettyPrint set to false
        WriteOptions optionsFalse = new WriteOptionsBuilder()
                .prettyPrint(false)
                .build();
        assertFalse(getPrettyPrintFlag(optionsFalse));

        // prettyPrint set to true
        WriteOptions optionsTrue = new WriteOptionsBuilder()
                .prettyPrint(true)
                .build();
        assertTrue(getPrettyPrintFlag(optionsTrue));
    }

    private static boolean getPrettyPrintFlag(WriteOptions options) throws Exception {
        Field f = WriteOptions.class.getDeclaredField("prettyPrint");
        f.setAccessible(true);
        return (Boolean) f.get(options);
    }
}
