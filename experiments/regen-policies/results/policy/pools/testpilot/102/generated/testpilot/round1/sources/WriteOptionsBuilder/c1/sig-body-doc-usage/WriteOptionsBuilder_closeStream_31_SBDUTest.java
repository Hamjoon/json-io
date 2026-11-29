package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_closeStream_31_SBDUTest {

    @Test
    public void testCloseStream() throws Exception {
        // default behavior – closeStream should be true
        WriteOptions defaultOptions = new WriteOptionsBuilder().build();
        boolean defaultClose = (Boolean) getCloseStreamField(defaultOptions);
        assertTrue("Default closeStream should be true", defaultClose);

        // explicit false – closeStream should be false
        WriteOptions customOptions = new WriteOptionsBuilder()
                .closeStream(false)
                .build();
        boolean customClose = (Boolean) getCloseStreamField(customOptions);
        assertFalse("closeStream should be false after calling closeStream(false)", customClose);
    }

    /**
     * Uses reflection to obtain the private {@code closeStream} field from a {@link WriteOptions}
     * instance.
     */
    private static Object getCloseStreamField(WriteOptions options) throws Exception {
        Field field = WriteOptions.class.getDeclaredField("closeStream");
        field.setAccessible(true);
        return field.get(options);
    }
}
