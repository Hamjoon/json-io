package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import com.cedarsoftware.io.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link MetaUtils#getArgForType(Converter, Class)}.
 */
public class MetaUtils_getArgForType_4_STest {

    @Test
    public void testGetArgForType() {
        // Arrange – a mock Converter (its behaviour is irrelevant for the default‑value logic)
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act & Assert – primitive types return their default boxed values
        assertEquals(Integer.valueOf(0), MetaUtils.getArgForType(mockConverter, int.class));
        assertEquals(Long.valueOf(0L), MetaUtils.getArgForType(mockConverter, long.class));
        assertEquals(Boolean.FALSE, MetaUtils.getArgForType(mockConverter, boolean.class));
        assertEquals(Character.valueOf('\0'), MetaUtils.getArgForType(mockConverter, char.class));
        assertEquals(Float.valueOf(0f), MetaUtils.getArgForType(mockConverter, float.class));
        assertEquals(Double.valueOf(0d), MetaUtils.getArgForType(mockConverter, double.class));
        assertEquals(Byte.valueOf((byte)0), MetaUtils.getArgForType(mockConverter, byte.class));
        assertEquals(Short.valueOf((short)0), MetaUtils.getArgForType(mockConverter, short.class));

        // Act & Assert – known non‑primitive types return sensible defaults
        assertEquals("", MetaUtils.getArgForType(mockConverter, String.class));

        // Act & Assert – an unknown reference type yields null
        class Dummy {}
        assertNull(MetaUtils.getArgForType(mockConverter, Dummy.class));
    }
}
