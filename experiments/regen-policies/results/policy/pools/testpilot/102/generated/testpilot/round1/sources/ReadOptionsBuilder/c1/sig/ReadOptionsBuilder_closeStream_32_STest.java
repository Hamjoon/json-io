package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class ReadOptionsBuilder_closeStream_32_STest {

    @Test
    public void testCloseStream() {
        // Test with closeStream set to true
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ReadOptionsBuilder returned = builder.closeStream(true);
        // The builder should be returned for fluent usage
        assertSame("closeStream should return the same builder instance", builder, returned);

        Object readOptions = builder.build(); // build the ReadOptions instance
        try {
            Field closeStreamField = readOptions.getClass().getDeclaredField("closeStream");
            closeStreamField.setAccessible(true);
            boolean closeStreamValue = (Boolean) closeStreamField.get(readOptions);
            assertTrue("closeStream flag should be true after calling closeStream(true)", closeStreamValue);
        } catch (Exception e) {
            fail("Reflection failed while checking closeStream flag (true case): " + e);
        }

        // Test with closeStream set to false
        builder = new ReadOptionsBuilder();
        builder.closeStream(false);
        readOptions = builder.build();
        try {
            Field closeStreamField = readOptions.getClass().getDeclaredField("closeStream");
            closeStreamField.setAccessible(true);
            boolean closeStreamValue = (Boolean) closeStreamField.get(readOptions);
            assertFalse("closeStream flag should be false after calling closeStream(false)", closeStreamValue);
        } catch (Exception e) {
            fail("Reflection failed while checking closeStream flag (false case): " + e);
        }
    }
}
