package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link JsonValue#getJavaTypeName()}.
 */
public class JsonValue_getJavaTypeName_14_SBTest {

    @Test
    public void testGetJavaTypeName() {
        // Case 1: getJavaType() returns a concrete class (String)
        JsonValue withStringType = Mockito.mock(JsonValue.class, Mockito.CALLS_REAL_METHODS);
        Mockito.doReturn(String.class).when(withStringType).getJavaType();

        String result = withStringType.getJavaTypeName();
        assertEquals("java.lang.String", result);

        // Case 2: getJavaType() returns null
        JsonValue withNullType = Mockito.mock(JsonValue.class, Mockito.CALLS_REAL_METHODS);
        Mockito.doReturn(null).when(withNullType).getJavaType();

        assertNull(withNullType.getJavaTypeName());
    }
}
