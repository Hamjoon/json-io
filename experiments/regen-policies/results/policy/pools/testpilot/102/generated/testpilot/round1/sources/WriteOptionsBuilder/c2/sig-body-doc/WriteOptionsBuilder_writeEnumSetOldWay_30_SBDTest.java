package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_writeEnumSetOldWay_30_SBDTest {

    @Test
    public void testWriteEnumSetOldWay() throws Exception {
        // Test that setting the flag to true is reflected in the built WriteOptions
        WriteOptionsBuilder builderTrue = new WriteOptionsBuilder();
        builderTrue.writeEnumSetOldWay(true);
        WriteOptions optionsTrue = builderTrue.build();

        Field flagField = WriteOptions.class.getDeclaredField("enumSetWrittenOldWay");
        flagField.setAccessible(true);
        boolean flagValueTrue = (Boolean) flagField.get(optionsTrue);
        assertTrue("enumSetWrittenOldWay should be true when writeEnumSetOldWay(true) is called", flagValueTrue);

        // Test that setting the flag to false is reflected in the built WriteOptions
        WriteOptionsBuilder builderFalse = new WriteOptionsBuilder();
        builderFalse.writeEnumSetOldWay(false);
        WriteOptions optionsFalse = builderFalse.build();

        boolean flagValueFalse = (Boolean) flagField.get(optionsFalse);
        assertFalse("enumSetWrittenOldWay should be false when writeEnumSetOldWay(false) is called", flagValueFalse);
    }
}
