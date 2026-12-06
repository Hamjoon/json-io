package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_skipNullFields_27_SBDTest {

    /**
     * Retrieves the value of the "skip null fields" setting from a {@link WriteOptions}
     * instance.  The implementation of {@code WriteOptions} has changed over time
     * (field name, getter name, etc.).  This helper method tries the most common
     * access patterns in order:
     * <ol>
     *   <li>Public method {@code skipNullFields()}</li>
     *   <li>Public method {@code isSkipNullFields()}</li>
     *   <li>Private field {@code skipNullFields}</li>
     * </ol>
     *
     * @param opts the {@code WriteOptions} instance
     * @return the configured value
     * @throws Exception if none of the expected members are present
     */
    private static boolean getSkipNullFields(WriteOptions opts) throws Exception {
        // 1. try a public no‑arg method named skipNullFields()
        try {
            Method m = WriteOptions.class.getMethod("skipNullFields");
            return (Boolean) m.invoke(opts);
        } catch (NoSuchMethodException ignored) { }

        // 2. try a public no‑arg method named isSkipNullFields()
        try {
            Method m = WriteOptions.class.getMethod("isSkipNullFields");
            return (Boolean) m.invoke(opts);
        } catch (NoSuchMethodException ignored) { }

        // 3. fall back to a private field named skipNullFields
        Field f = WriteOptions.class.getDeclaredField("skipNullFields");
        f.setAccessible(true);
        return (Boolean) f.get(opts);
    }

    @Test
    public void testSkipNullFields() throws Exception {
        // true -> null fields should be skipped
        WriteOptionsBuilder builderTrue = new WriteOptionsBuilder();
        WriteOptions optsTrue = builderTrue.skipNullFields(true).build();

        assertTrue("skipNullFields should be true when set to true",
                getSkipNullFields(optsTrue));

        // false -> null fields should be written
        WriteOptionsBuilder builderFalse = new WriteOptionsBuilder();
        WriteOptions optsFalse = builderFalse.skipNullFields(false).build();

        assertFalse("skipNullFields should be false when set to false",
                getSkipNullFields(optsFalse));
    }
}
