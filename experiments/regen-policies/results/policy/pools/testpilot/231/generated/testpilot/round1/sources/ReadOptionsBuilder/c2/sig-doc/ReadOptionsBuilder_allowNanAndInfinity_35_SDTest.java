package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link ReadOptionsBuilder#allowNanAndInfinity(boolean)}.
 */
public class ReadOptionsBuilder_allowNanAndInfinity_35_SDTest {

    @Test
    public void testAllowNanAndInfinity() {
        // ----- case: allowNanAndInfinity(true) -----
        ReadOptionsBuilder builderTrue = new ReadOptionsBuilder();
        builderTrue.allowNanAndInfinity(true);
        Object readOptionsTrue = builderTrue.build(); // returns a ReadOptions instance

        boolean flagTrue = extractAllowNanAndInfinity(readOptionsTrue);
        assertTrue("allowNanAndInfinity should be true when set to true", flagTrue);

        // ----- case: allowNanAndInfinity(false) -----
        ReadOptionsBuilder builderFalse = new ReadOptionsBuilder();
        builderFalse.allowNanAndInfinity(false);
        Object readOptionsFalse = builderFalse.build();

        boolean flagFalse = extractAllowNanAndInfinity(readOptionsFalse);
        assertFalse("allowNanAndInfinity should be false when set to false", flagFalse);
    }

    /**
     * Uses reflection to read the private {@code allowNanAndInfinity} field from the
     * {@code ReadOptions} instance returned by {@link ReadOptionsBuilder#build()}.
     *
     * @param readOptions the ReadOptions instance
     * @return the value of the {@code allowNanAndInfinity} flag
     */
    private boolean extractAllowNanAndInfinity(Object readOptions) {
        try {
            Field field = readOptions.getClass().getDeclaredField("allowNanAndInfinity");
            field.setAccessible(true);
            return (Boolean) field.get(readOptions);
        } catch (Exception e) {
            throw new RuntimeException("Unable to access allowNanAndInfinity field", e);
        }
    }
}
