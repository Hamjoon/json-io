package com.cedarsoftware.io;

import com.cedarsoftware.io.Primitives;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.Date;
import java.util.List;

public class Primitives_isNativeJsonType_2_STest {

    @Test
    public void testIsNativeJsonType() {
        // Types that should be recognised as native JSON types
        Class<?>[] nativeTypes = {
                int.class,
                Integer.class,
                long.class,
                Long.class,
                double.class,
                Double.class,
                boolean.class,
                Boolean.class,
                String.class,
                BigDecimal.class,
                BigInteger.class
        };

        for (Class<?> c : nativeTypes) {
            assertTrue("Expected native JSON type for: " + c.getName(),
                    Primitives.isNativeJsonType(c));
        }

        // Types that should NOT be recognised as native JSON types
        Class<?>[] nonNativeTypes = {
                Object.class,
                Date.class,
                List.class,
                Primitives.class
        };

        for (Class<?> c : nonNativeTypes) {
            assertFalse("Did not expect native JSON type for: " + c.getName(),
                    Primitives.isNativeJsonType(c));
        }
    }
}
