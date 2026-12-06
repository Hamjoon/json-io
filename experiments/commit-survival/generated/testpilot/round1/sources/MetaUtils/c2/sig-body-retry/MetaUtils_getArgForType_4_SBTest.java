package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import com.cedarsoftware.io.Converter;               // <-- added import
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.HashMap;
import java.lang.reflect.Array;

public class MetaUtils_getArgForType_4_SBTest {

    @Test
    public void testGetArgForType() {
        // Arrange – create a mock Converter that returns sensible defaults for primitives
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(Mockito.isNull(), Mockito.eq(int.class))).thenReturn(0);
        Mockito.when(mockConverter.convert(Mockito.isNull(), Mockito.eq(boolean.class))).thenReturn(false);

        // Act & Assert – primitive int
        Object intResult = MetaUtils.getArgForType(mockConverter, int.class);
        assertEquals("Primitive int should be converted to 0", 0, intResult);

        // Act & Assert – primitive boolean
        Object boolResult = MetaUtils.getArgForType(mockConverter, boolean.class);
        assertEquals("Primitive boolean should be converted to false", false, boolResult);

        // Act & Assert – array type (empty array)
        Object arrayResult = MetaUtils.getArgForType(mockConverter, String[].class);
        assertTrue("Result should be a String[]", arrayResult instanceof String[]);
        assertEquals("Array length should be 0", 0, Array.getLength(arrayResult));

        // Act & Assert – unmapped, non‑primitive, non‑array type should return null
        Object nullResult = MetaUtils.getArgForType(mockConverter, HashMap.class);
        assertNull("Unmapped class should return null", nullResult);
    }
}
