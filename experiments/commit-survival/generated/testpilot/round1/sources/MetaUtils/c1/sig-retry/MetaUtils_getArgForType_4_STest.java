package com.cedarsoftware.io;

import com.cedarsoftware.util.io.Converter;
import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link MetaUtils#getArgForType(Converter, Class)}.
 */
public class MetaUtils_getArgForType_4_STest {

    // Simple dummy class used as the argument type in the test.
    private static class Dummy {}

    @Test
    public void testGetArgForType() {
        // Arrange: create a mock Converter that returns a known value for Dummy.class
        Converter mockConverter = Mockito.mock(Converter.class);
        String expected = "dummyArgument";
        Mockito.when(mockConverter.getArg(Dummy.class)).thenReturn(expected);

        // Act 1: invoke with a non‑null converter
        Object actual = MetaUtils.getArgForType(mockConverter, Dummy.class);

        // Assert 1: the value returned by MetaUtils matches the mock's return value
        assertEquals("MetaUtils should return the value supplied by the Converter", expected, actual);
        // Verify that the converter's getArg method was called exactly once with the correct class
        Mockito.verify(mockConverter, Mockito.times(1)).getArg(Dummy.class);

        // Act 2: invoke with a null converter (should safely return null)
        Object nullResult = MetaUtils.getArgForType(null, Dummy.class);

        // Assert 2: a null converter yields a null result
        assertNull("MetaUtils should return null when the Converter is null", nullResult);
    }
}
