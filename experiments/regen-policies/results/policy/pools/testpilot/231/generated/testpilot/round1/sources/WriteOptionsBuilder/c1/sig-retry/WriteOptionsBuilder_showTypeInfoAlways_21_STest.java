package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.junit.Assert.assertTrue;

/**
 * Tests the {@code showTypeInfoAlways()} method of {@link WriteOptionsBuilder}.
 * The method should configure the builder so that the resulting {@link WriteOptions}
 * instance reports that type‑info is always shown.
 *
 * The exact API of {@link WriteOptions} may vary between library versions
 * (e.g., the presence of {@code getTypeInfo()}, an {@code TypeInfo} enum,
 * or a simple {@code boolean} flag).  To keep the test robust across versions,
 * the verification is performed via reflection, checking for a boolean flag
 * named {@code showTypeInfo} (or an accessor method such as {@code isShowTypeInfo()}
 * or {@code getShowTypeInfo()}).
 */
public class WriteOptionsBuilder_showTypeInfoAlways_21_STest {

    @Test
    public void testShowTypeInfoAlways() throws Exception {
        // Build a WriteOptions instance with the showTypeInfoAlways() flag enabled
        WriteOptions options = new WriteOptionsBuilder()
                                    .showTypeInfoAlways()
                                    .build();

        // Try to obtain the boolean flag that indicates type‑info is always shown.
        Boolean showTypeInfo = null;

        // 1. Look for a conventional "isShowTypeInfo()" accessor.
        try {
            Method m = options.getClass().getMethod("isShowTypeInfo");
            showTypeInfo = (Boolean) m.invoke(options);
        } catch (NoSuchMethodException ignored) {
            // 2. Fallback to a "getShowTypeInfo()" accessor if present.
            try {
                Method m = options.getClass().getMethod("getShowTypeInfo");
                showTypeInfo = (Boolean) m.invoke(options);
            } catch (NoSuchMethodException ignored2) {
                // 3. As a last resort, access a field named "showTypeInfo" directly.
                Field f = options.getClass().getDeclaredField("showTypeInfo");
                f.setAccessible(true);
                showTypeInfo = (Boolean) f.get(options);
            }
        }

        // Verify that the flag is true, meaning the builder configured ALWAYS.
        assertTrue("The builder should set typeInfo to ALWAYS", Boolean.TRUE.equals(showTypeInfo));
    }
}
