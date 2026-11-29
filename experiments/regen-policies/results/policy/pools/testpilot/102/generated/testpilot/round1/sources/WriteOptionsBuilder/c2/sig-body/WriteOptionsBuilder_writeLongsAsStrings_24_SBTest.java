package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class WriteOptionsBuilder_writeLongsAsStrings_24_SBTest {

    @Test
    public void testWriteLongsAsStrings() throws Exception {
        // true case
        WriteOptionsBuilder builderTrue = new WriteOptionsBuilder();
        Object optionsTrue = builderTrue.writeLongsAsStrings(true).build();

        Field fieldTrue = optionsTrue.getClass().getDeclaredField("writeLongsAsStrings");
        fieldTrue.setAccessible(true);
        boolean resultTrue = (boolean) fieldTrue.get(optionsTrue);
        assertTrue("writeLongsAsStrings should be true when set to true", resultTrue);

        // false case
        WriteOptionsBuilder builderFalse = new WriteOptionsBuilder();
        Object optionsFalse = builderFalse.writeLongsAsStrings(false).build();

        Field fieldFalse = optionsFalse.getClass().getDeclaredField("writeLongsAsStrings");
        fieldFalse.setAccessible(true);
        boolean resultFalse = (boolean) fieldFalse.get(optionsFalse);
        assertFalse("writeLongsAsStrings should be false when set to false", resultFalse);
    }
}
