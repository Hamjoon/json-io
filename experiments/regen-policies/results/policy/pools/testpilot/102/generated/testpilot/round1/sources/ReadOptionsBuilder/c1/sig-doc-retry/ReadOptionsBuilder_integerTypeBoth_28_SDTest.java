package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_integerTypeBoth_28_SDTest {

    @Test
    public void testIntegerTypeBoth() throws Exception {
        // create a builder with default settings
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // default options – integer type should NOT be BOTH
        ReadOptions defaultOptions = builder.build();
        Object defaultIntType = extractIntegerType(defaultOptions);
        assertNotNull("Default integer type should be present", defaultIntType);
        assertNotEquals("Default integer type must not be BOTH",
                "BOTH", defaultIntType.toString());

        // apply the integerTypeBoth() configuration
        builder.integerTypeBoth();

        // build again – integer type must now be BOTH
        ReadOptions bothOptions = builder.build();
        Object bothIntType = extractIntegerType(bothOptions);
        assertNotNull("Integer type after calling integerTypeBoth() should be present", bothIntType);
        assertEquals("Integer type must be BOTH after configuration",
                "BOTH", bothIntType.toString());
    }

    /**
     * Uses reflection to obtain the internal integer‑type setting from a {@link ReadOptions}
     * instance.  The exact field name may differ between library versions, so we try a few
     * sensible candidates before giving up.
     */
    private static Object extractIntegerType(ReadOptions options) throws Exception {
        Class<?> clazz = options.getClass();

        // try the most likely field name first
        String[] possibleNames = {"integerType", "intType", "integerTypeEnum", "intEnum"};
        for (String name : possibleNames) {
            try {
                Field f = clazz.getDeclaredField(name);
                f.setAccessible(true);
                return f.get(options);
            } catch (NoSuchFieldException ignored) {
                // continue searching
            }
        }

        // fallback: look for any enum field that contains "int" in its name
        for (Field f : clazz.getDeclaredFields()) {
            if (f.getType().isEnum() && f.getName().toLowerCase().contains("int")) {
                f.setAccessible(true);
                return f.get(options);
            }
        }

        // if we reach here the library version does not expose the setting;
        // return null so the test can fail with a clear message.
        return null;
    }
}
