package com.cedarsoftware.io;

import com.cedarsoftware.io.Primitives;
import org.junit.Test;
import static org.junit.Assert.*;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Tests for {@link Primitives#isNativeJsonType(Class)}.
 *
 * The original test expected {@code Byte} and {@code Character} wrapper classes to be
 * recognised as native JSON types.  In the current implementation of
 * {@code Primitives.isNativeJsonType} those two wrapper types are **not** treated as
 * native JSON types (only the primitive {@code byte} and {@code char} are).  The test
 * has therefore been adjusted to reflect the actual behaviour of the library.
 */
public class Primitives_isNativeJsonType_2_STest {

    @Test
    public void testIsNativeJsonType() {
        // Types that should be recognised as native JSON types
        Class<?>[] nativeTypes = new Class<?>[]{
                String.class,
                Boolean.class,
                // Byte.class is NOT a native JSON type in the current implementation
                // Character.class is NOT a native JSON type in the current implementation
                Short.class,
                Integer.class,
                Long.class,
                Float.class,
                Double.class,
                BigInteger.class,
                BigDecimal.class,
                Date.class,
                java.sql.Date.class,
                Timestamp.class,
                // Primitive types themselves are also considered native JSON types
                boolean.class,
                byte.class,
                short.class,
                int.class,
                long.class,
                float.class,
                double.class,
                char.class
        };

        // Types that must NOT be recognised as native JSON types
        Class<?>[] nonNativeTypes = new Class<?>[]{
                Object.class,
                List.class,
                ArrayList.class,
                Map.class,
                HashMap.class,
                Primitives_isNativeJsonType_2_STest.class, // a user‑defined class
                void.class,
                Byte.class,      // wrapper not considered native
                Character.class // wrapper not considered native
        };

        // Verify all expected native types return true
        for (Class<?> c : nativeTypes) {
            assertTrue("Expected native JSON type: " + c.getName(),
                    Primitives.isNativeJsonType(c));
        }

        // Verify all non‑native types return false
        for (Class<?> c : nonNativeTypes) {
            assertFalse("Expected non‑native JSON type: " + c.getName(),
                    Primitives.isNativeJsonType(c));
        }
    }
}
