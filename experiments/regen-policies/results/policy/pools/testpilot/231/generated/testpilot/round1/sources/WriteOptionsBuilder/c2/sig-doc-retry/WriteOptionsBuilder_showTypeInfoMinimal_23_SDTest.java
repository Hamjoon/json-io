package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_showTypeInfoMinimal_23_SDTest {

    /**
     * Helper that extracts the type‑info setting from a {@link WriteOptions} instance.
     * <p>
     * The JSON‑IO library has evolved: older versions expose a {@code getTypeInfo()}
     * method returning an enum, newer versions expose a boolean {@code isShowTypeInfo()}
     * (or {@code getShowTypeInfo()}).  This helper works with any of those signatures,
     * falling back to {@code null} if none are present.
     */
    private static Object extractTypeInfo(WriteOptions options) {
        // 1. Try the newer enum‑based accessor
        try {
            Method m = options.getClass().getMethod("getTypeInfo");
            return m.invoke(options);
        } catch (NoSuchMethodException | IllegalAccessException | InvocationTargetException ignored) {
            // continue to next strategy
        }

        // 2. Try the older boolean accessor (isShowTypeInfo)
        try {
            Method m = options.getClass().getMethod("isShowTypeInfo");
            return m.invoke(options);
        } catch (NoSuchMethodException | IllegalAccessException | InvocationTargetException ignored) {
            // continue
        }

        // 3. Try the older boolean accessor (getShowTypeInfo)
        try {
            Method m = options.getClass().getMethod("getShowTypeInfo");
            return m.invoke(options);
        } catch (NoSuchMethodException | IllegalAccessException | InvocationTargetException ignored) {
            // continue
        }

        // If we get here the API is not recognised – return null so the test can fail clearly.
        return null;
    }

    @Test
    public void testShowTypeInfoMinimal() {
        // -----------------------------------------------------------------
        // Default builder – should NOT be MINIMAL (or should not show type info)
        // -----------------------------------------------------------------
        WriteOptionsBuilder defaultBuilder = new WriteOptionsBuilder();
        WriteOptions defaultOptions = defaultBuilder.build();

        Object defaultInfo = extractTypeInfo(defaultOptions);
        assertNotNull("Unable to determine default type‑info setting via reflection", defaultInfo);

        if (defaultInfo instanceof Boolean) {
            // In boolean‑based APIs the default is typically false (no type info)
            assertFalse("Default should not show type info", (Boolean) defaultInfo);
        } else {
            // Enum‑based APIs – ensure it is not the MINIMAL constant
            assertNotEquals("Default type info should not be MINIMAL",
                    "MINIMAL", defaultInfo.toString());
        }

        // -----------------------------------------------------------------
        // Builder after invoking showTypeInfoMinimal – should be MINIMAL
        // -----------------------------------------------------------------
        WriteOptionsBuilder minimalBuilder = new WriteOptionsBuilder();
        // verify fluent return (optional but harmless)
        WriteOptionsBuilder returned = minimalBuilder.showTypeInfoMinimal();
        assertSame("showTypeInfoMinimal should return the same builder instance",
                minimalBuilder, returned);

        WriteOptions minimalOptions = minimalBuilder.build();
        Object minimalInfo = extractTypeInfo(minimalOptions);
        assertNotNull("Unable to determine minimal type‑info setting via reflection", minimalInfo);

        if (minimalInfo instanceof Boolean) {
            // Boolean‑based API – minimal mode means type info is shown
            assertTrue("showTypeInfoMinimal should enable type info", (Boolean) minimalInfo);
        } else {
            // Enum‑based API – the enum's name should be MINIMAL
            assertEquals("showTypeInfoMinimal must set typeInfo to MINIMAL",
                    "MINIMAL", minimalInfo.toString());
        }
    }
}
