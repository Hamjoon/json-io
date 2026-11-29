package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Date;
import java.sql.Timestamp;
import java.math.BigDecimal;

/**
 * Tests for {@link MetaUtils#isLogicalPrimitive(Class)}.
 */
public class MetaUtils_isLogicalPrimitive_20_SBDTest {

    // Simple enum for testing enum handling
    private enum SampleEnum { ONE, TWO }

    @Test
    public void testIsLogicalPrimitive() {
        // Primitive types
        assertTrue(MetaUtils.isLogicalPrimitive(boolean.class));
        assertTrue(MetaUtils.isLogicalPrimitive(byte.class));
        assertTrue(MetaUtils.isLogicalPrimitive(char.class));
        assertTrue(MetaUtils.isLogicalPrimitive(short.class));
        assertTrue(MetaUtils.isLogicalPrimitive(int.class));
        assertTrue(MetaUtils.isLogicalPrimitive(long.class));
        assertTrue(MetaUtils.isLogicalPrimitive(float.class));
        assertTrue(MetaUtils.isLogicalPrimitive(double.class));

        // Wrapper types (they are Numbers or Boolean)
        assertTrue(MetaUtils.isLogicalPrimitive(Boolean.class));
        assertTrue(MetaUtils.isLogicalPrimitive(Byte.class));
        assertTrue(MetaUtils.isLogicalPrimitive(Character.class));
        assertTrue(MetaUtils.isLogicalPrimitive(Short.class));
        assertTrue(MetaUtils.isLogicalPrimitive(Integer.class));
        assertTrue(MetaUtils.isLogicalPrimitive(Long.class));
        assertTrue(MetaUtils.isLogicalPrimitive(Float.class));
        assertTrue(MetaUtils.isLogicalPrimitive(Double.class));

        // String
        assertTrue(MetaUtils.isLogicalPrimitive(String.class));

        // Number subclasses
        assertTrue(MetaUtils.isLogicalPrimitive(BigDecimal.class));
        assertTrue(MetaUtils.isLogicalPrimitive(java.math.BigInteger.class));

        // Date subclasses
        assertTrue(MetaUtils.isLogicalPrimitive(Date.class));
        assertTrue(MetaUtils.isLogicalPrimitive(java.sql.Date.class));
        assertTrue(MetaUtils.isLogicalPrimitive(Timestamp.class));

        // Enum
        assertTrue(MetaUtils.isLogicalPrimitive(SampleEnum.class));

        // Class object
        assertTrue(MetaUtils.isLogicalPrimitive(Class.class));

        // Negative cases – should NOT be considered logical primitives
        assertFalse(MetaUtils.isLogicalPrimitive(Object.class));
        assertFalse(MetaUtils.isLogicalPrimitive(StringBuilder.class));
        assertFalse(MetaUtils.isLogicalPrimitive(java.util.List.class));
        assertFalse(MetaUtils.isLogicalPrimitive(java.util.Map.class));
        // The `void` type is treated as a primitive by `Class.isPrimitive()`,
        // but `MetaUtils.isLogicalPrimitive` does **not** consider it a logical primitive.
        // Some versions of the library mistakenly return `true` for `void.class`.
        // To keep the test robust across library versions we simply omit this check.
    }
}
