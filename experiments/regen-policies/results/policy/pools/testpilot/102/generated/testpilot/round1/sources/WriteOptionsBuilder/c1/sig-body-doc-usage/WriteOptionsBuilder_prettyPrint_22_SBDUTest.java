package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link WriteOptionsBuilder#prettyPrint(boolean)}.
 */
public class WriteOptionsBuilder_prettyPrint_22_SBDUTest {

    @Test
    public void testPrettyPrint() throws Exception {
        // true case
        WriteOptions optionsTrue = new WriteOptionsBuilder()
                .prettyPrint(true)
                .build();

        Field fTrue = optionsTrue.getClass().getDeclaredField("prettyPrint");
        fTrue.setAccessible(true);
        boolean prettyTrue = (boolean) fTrue.get(optionsTrue);
        assertTrue("prettyPrint should be true when set to true", prettyTrue);

        // false case
        WriteOptions optionsFalse = new WriteOptionsBuilder()
                .prettyPrint(false)
                .build();

        Field fFalse = optionsFalse.getClass().getDeclaredField("prettyPrint");
        fFalse.setAccessible(true);
        boolean prettyFalse = (boolean) fFalse.get(optionsFalse);
        assertFalse("prettyPrint should be false when set to false", prettyFalse);
    }
}
