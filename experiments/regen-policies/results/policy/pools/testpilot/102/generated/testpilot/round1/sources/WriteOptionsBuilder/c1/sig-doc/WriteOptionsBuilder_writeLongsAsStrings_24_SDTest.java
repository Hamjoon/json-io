package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_writeLongsAsStrings_24_SDTest {

    @Test
    public void testWriteLongsAsStrings() throws Exception {
        // true case
        WriteOptionsBuilder builderTrue = new WriteOptionsBuilder();
        WriteOptions optionsTrue = builderTrue.writeLongsAsStrings(true).build();
        assertTrue("writeLongsAsStrings(true) should result in option being true",
                getWriteLongsAsStringsFlag(optionsTrue));

        // false case
        WriteOptionsBuilder builderFalse = new WriteOptionsBuilder();
        WriteOptions optionsFalse = builderFalse.writeLongsAsStrings(false).build();
        assertFalse("writeLongsAsStrings(false) should result in option being false",
                getWriteLongsAsStringsFlag(optionsFalse));
    }

    /**
     * Uses reflection to obtain the boolean flag from the WriteOptions instance.
     * The actual getter name may be either {@code isWriteLongsAsStrings} or
     * {@code getWriteLongsAsStrings} depending on the library version.
     */
    private boolean getWriteLongsAsStringsFlag(Object options) throws Exception {
        try {
            Method getter = options.getClass().getMethod("isWriteLongsAsStrings");
            return (Boolean) getter.invoke(options);
        } catch (NoSuchMethodException e) {
            Method getter = options.getClass().getMethod("getWriteLongsAsStrings");
            return (Boolean) getter.invoke(options);
        }
    }
}
