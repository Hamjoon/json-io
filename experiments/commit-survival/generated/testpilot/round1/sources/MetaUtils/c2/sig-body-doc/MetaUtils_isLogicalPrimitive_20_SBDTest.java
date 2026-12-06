package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigDecimal;
import java.util.Date;
import java.sql.Date as SqlDate;
import java.time.LocalDate;
import java.util.List;
import java.util.ArrayList;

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

        // Wrapper types (they are not primitives but are Numbers, which are considered logical primitives)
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

        // Number subclasses beyond the wrappers
        assertTrue(MetaUtils.isLogicalPrimitive(BigDecimal.class));

        // Date subclasses
        assertTrue(MetaUtils.isLogicalPrimitive(Date.class));
        assertTrue(MetaUtils.isLogicalPrimitive(SqlDate.class));

        // Enum
        assertTrue(MetaUtils.isLogicalPrimitive(SampleEnum.class));

        // Class object
        assertTrue(MetaUtils.isLogicalPrimitive(Class.class));

        // Types that should NOT be considered logical primitives
        assertFalse(MetaUtils.isLogicalPrimitive(Object.class));
        assertFalse(MetaUtils.isLogicalPrimitive(List.class));
        assertFalse(MetaUtils.isLogicalPrimitive(ArrayList.class));
        assertFalse(MetaUtils.isLogicalPrimitive(LocalDate.class)); // not a java.util.Date
        assertFalse(MetaUtils.isLogicalPrimitive(MetaUtils_isLogicalPrimitive_20_SBDTest.class));
    }
}
