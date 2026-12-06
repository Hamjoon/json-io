package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class WriteOptionsBuilder_prettyPrint_21_SBUTest {

    @Test
    public void testPrettyPrint() throws Exception {
        // true case
        WriteOptions optionsTrue = new WriteOptionsBuilder()
                .prettyPrint(true)
                .build();

        Field prettyPrintField = optionsTrue.getClass().getDeclaredField("prettyPrint");
        prettyPrintField.setAccessible(true);
        Object valueTrue = prettyPrintField.get(optionsTrue);
        assertTrue("prettyPrint should be true when set to true", (Boolean) valueTrue);

        // false case
        WriteOptions optionsFalse = new WriteOptionsBuilder()
                .prettyPrint(false)
                .build();

        Field prettyPrintField2 = optionsFalse.getClass().getDeclaredField("prettyPrint");
        prettyPrintField2.setAccessible(true);
        Object valueFalse = prettyPrintField2.get(optionsFalse);
        assertFalse("prettyPrint should be false when set to false", (Boolean) valueFalse);
    }
}
