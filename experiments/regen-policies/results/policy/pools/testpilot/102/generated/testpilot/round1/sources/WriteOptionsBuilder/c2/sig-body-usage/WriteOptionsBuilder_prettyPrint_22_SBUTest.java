package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_prettyPrint_22_SBUTest {

    @Test
    public void testPrettyPrint() throws Exception {
        // true case
        WriteOptions optionsTrue = new WriteOptionsBuilder()
                .prettyPrint(true)
                .build();

        Field prettyFieldTrue = optionsTrue.getClass().getDeclaredField("prettyPrint");
        prettyFieldTrue.setAccessible(true);
        assertTrue("prettyPrint should be true when set to true", (Boolean) prettyFieldTrue.get(optionsTrue));

        // false case
        WriteOptions optionsFalse = new WriteOptionsBuilder()
                .prettyPrint(false)
                .build();

        Field prettyFieldFalse = optionsFalse.getClass().getDeclaredField("prettyPrint");
        prettyFieldFalse.setAccessible(true);
        assertFalse("prettyPrint should be false when set to false", (Boolean) prettyFieldFalse.get(optionsFalse));
    }
}
