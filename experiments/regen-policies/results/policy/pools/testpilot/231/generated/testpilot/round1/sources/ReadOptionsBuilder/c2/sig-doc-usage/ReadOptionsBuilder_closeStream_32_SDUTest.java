package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link ReadOptionsBuilder#closeStream(boolean)}.
 */
public class ReadOptionsBuilder_closeStream_32_SDUTest {

    @Test
    public void testCloseStream() throws Exception {
        // 1. Verify the default value (should be true)
        ReadOptions defaultOptions = new ReadOptionsBuilder().build();
        boolean defaultClose = (boolean) getPrivateField(defaultOptions, "closeStream");
        assertTrue("The default closeStream flag should be true", defaultClose);

        // 2. Verify that setting the flag to false is respected
        ReadOptions customOptions = new ReadOptionsBuilder()
                .closeStream(false)
                .build();
        boolean customClose = (boolean) getPrivateField(customOptions, "closeStream");
        assertFalse("The closeStream flag should be false after calling closeStream(false)", customClose);
    }

    /**
     * Utility method to read a private field via reflection.
     *
     * @param target    the object containing the field
     * @param fieldName the name of the field
     * @return the value of the field
     * @throws Exception if reflection fails
     */
    private static Object getPrivateField(Object target, String fieldName) throws Exception {
        Field field = target.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        return field.get(target);
    }
}
