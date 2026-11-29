package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import com.cedarsoftware.io.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.Arrays;
import java.util.List;

/**
 * Tests for {@link MetaUtils#newInstance(Converter, Class, java.util.Collection)}.
 */
public class MetaUtils_newInstance_8_STest {

    /** Simple bean used for the test – has a two‑arg constructor and public fields. */
    public static class Simple {
        public String s;
        public int i;

        public Simple(String s, int i) {
            this.s = s;
            this.i = i;
        }
    }

    @Test
    public void testNewInstance() {
        // Arrange – a mock Converter that simply returns the supplied value unchanged.
        Converter converter = Mockito.mock(Converter.class);
        Mockito.when(converter.convert(Mockito.any(), Mockito.any()))
               .thenAnswer(invocation -> invocation.getArgument(0));

        List<Object> args = Arrays.asList("testString", 123);

        // Act – ask MetaUtils to create a new Simple instance.
        Object result = MetaUtils.newInstance(converter, Simple.class, args);

        // Assert – the object is correctly instantiated and its fields are set.
        assertNotNull("Result should not be null", result);
        assertTrue("Result should be an instance of Simple", result instanceof Simple);
        Simple simple = (Simple) result;
        assertEquals("Field 's' should be set from constructor argument", "testString", simple.s);
        assertEquals("Field 'i' should be set from constructor argument", 123, simple.i);
    }
}
