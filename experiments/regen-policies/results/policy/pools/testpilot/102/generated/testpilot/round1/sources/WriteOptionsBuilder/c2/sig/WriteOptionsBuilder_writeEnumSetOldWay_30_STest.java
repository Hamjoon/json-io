package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

public class WriteOptionsBuilder_writeEnumSetOldWay_30_STest {

    @Test
    public void testWriteEnumSetOldWay() throws Exception {
        // Test that enabling the old‑way handling results in the flag being true
        WriteOptions optionsTrue = new WriteOptionsBuilder()
                .writeEnumSetOldWay(true)
                .build();

        Field flagField = WriteOptions.class.getDeclaredField("writeEnumSetOldWay");
        flagField.setAccessible(true);
        Object trueValue = flagField.get(optionsTrue);
        assertTrue("writeEnumSetOldWay should be true when set to true", Boolean.TRUE.equals(trueValue));

        // Test that disabling the old‑way handling results in the flag being false
        WriteOptions optionsFalse = new WriteOptionsBuilder()
                .writeEnumSetOldWay(false)
                .build();

        Object falseValue = flagField.get(optionsFalse);
        assertTrue("writeEnumSetOldWay should be false when set to false", Boolean.FALSE.equals(falseValue));
    }
}
