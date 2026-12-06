package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_writeLongsAsStrings_24_SBDUTest {

    @Test
    public void testWriteLongsAsStrings() throws Exception {
        // true case
        WriteOptions optionsTrue = new WriteOptionsBuilder()
                .writeLongsAsStrings(true)
                .build();

        Field field = optionsTrue.getClass().getDeclaredField("writeLongsAsStrings");
        field.setAccessible(true);
        assertTrue("writeLongsAsStrings should be true when set to true", (Boolean) field.get(optionsTrue));

        // false case (explicitly set to false)
        WriteOptions optionsFalse = new WriteOptionsBuilder()
                .writeLongsAsStrings(false)
                .build();

        Field field2 = optionsFalse.getClass().getDeclaredField("writeLongsAsStrings");
        field2.setAccessible(true);
        assertFalse("writeLongsAsStrings should be false when set to false", (Boolean) field2.get(optionsFalse));
    }
}
