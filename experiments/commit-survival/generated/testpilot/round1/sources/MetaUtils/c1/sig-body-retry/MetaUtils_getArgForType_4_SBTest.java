package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import com.cedarsoftware.io.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.lang.reflect.Array;

/**
 * Tests for {@link MetaUtils#getArgForType(Converter, Class)}.
 */
public class MetaUtils_getArgForType_4_SBTest {

    @Test
    public void testGetArgForType() {
        // Mock a Converter – only the primitive branch uses it.
        Converter converter = Mockito.mock(Converter.class);
        Mockito.when(converter.convert(Mockito.isNull(), Mockito.eq(int.class))).thenReturn(0);

        // 1️⃣ Primitive handling – should delegate to the converter.
        Object intResult = MetaUtils.getArgForType(converter, int.class);
        assertEquals("Primitive int should be resolved via Converter", 0, intResult);
        Mockito.verify(converter).convert(null, int.class);

        // 2️⃣ Unknown non‑primitive, non‑mapped class – should return null.
        class Unmapped {}
        Object unmappedResult = MetaUtils.getArgForType(converter, Unmapped.class);
        assertNull("Unmapped class should yield null", unmappedResult);

        // 3️⃣ Array handling – should return an empty array of the correct component type.
        Object arrayResult = MetaUtils.getArgForType(converter, String[].class);
        assertNotNull("Array result must not be null", arrayResult);
        assertTrue("Result must be an array", arrayResult.getClass().isArray());
        assertEquals("Component type must be String", String.class, arrayResult.getClass().getComponentType());
        assertEquals("Array length must be zero", 0, Array.getLength(arrayResult));
    }
}
