package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import static org.mockito.Mockito.*;

public class JsonValue_getJavaTypeName_14_SBTest {

    @Test
    public void testGetJavaTypeName() {
        // Case 1: getJavaType() returns null → getJavaTypeName() should return null
        JsonValue jsonValueNull = Mockito.mock(JsonValue.class, Mockito.CALLS_REAL_METHODS);
        when(jsonValueNull.getJavaType()).thenReturn(null);
        assertNull("Expected null when underlying Java type is null", jsonValueNull.getJavaTypeName());

        // Case 2: getJavaType() returns a concrete class → getJavaTypeName() should return its fully‑qualified name
        JsonValue jsonValueString = Mockito.mock(JsonValue.class, Mockito.CALLS_REAL_METHODS);
        // Cast is required to satisfy Mockito's generic type inference
        when(jsonValueString.getJavaType()).thenReturn((Class<?>) String.class);
        assertEquals("java.lang.String", jsonValueString.getJavaTypeName());
    }
}
