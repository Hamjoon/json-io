package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_closeStream_31_SUTest {

    @Test
    public void testCloseStream() throws Exception {
        // ----- case 1: closeStream set to true -----
        WriteOptions optionsTrue = new WriteOptionsBuilder()
                .closeStream(true)
                .build();

        // Prefer a public accessor if it exists
        boolean closeTrue;
        try {
            closeTrue = (boolean) optionsTrue.getClass()
                    .getMethod("isCloseStream")
                    .invoke(optionsTrue);
        } catch (NoSuchMethodException e) {
            // Fall back to reflection on the private field
            Field f = optionsTrue.getClass().getDeclaredField("closeStream");
            f.setAccessible(true);
            closeTrue = (boolean) f.get(optionsTrue);
        }
        assertTrue("closeStream should be true when set to true", closeTrue);

        // ----- case 2: closeStream set to false -----
        WriteOptions optionsFalse = new WriteOptionsBuilder()
                .closeStream(false)
                .build();

        boolean closeFalse;
        try {
            closeFalse = (boolean) optionsFalse.getClass()
                    .getMethod("isCloseStream")
                    .invoke(optionsFalse);
        } catch (NoSuchMethodException e) {
            Field f = optionsFalse.getClass().getDeclaredField("closeStream");
            f.setAccessible(true);
            closeFalse = (boolean) f.get(optionsFalse);
        }
        assertFalse("closeStream should be false when set to false", closeFalse);

        // ----- fluent API test: the builder returns itself -----
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        WriteOptionsBuilder returned = builder.closeStream(true);
        assertSame("closeStream should return the same builder instance for fluent chaining",
                builder, returned);
    }
}
