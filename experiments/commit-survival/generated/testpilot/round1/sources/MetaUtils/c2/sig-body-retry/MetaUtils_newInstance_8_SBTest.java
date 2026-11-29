package com.cedarsoftware.io;

import com.cedarsoftware.util.io.Converter;
import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;

import static org.junit.Assert.*;

public class MetaUtils_newInstance_8_SBTest {

    /**
     * Verify that {@link MetaUtils#newInstance(Converter, Class, Collection)} correctly
     * selects and invokes the appropriate constructor based on the supplied argument
     * collection and that it also works when the argument collection is {@code null}
     * (i.e., the no‑arg constructor path). The test uses a simple POJO with three
     * constructors and a Mockito‑mocked {@link Converter} that simply returns the
     * supplied argument unchanged.
     */
    @Test
    public void testNewInstance() {
        // --------------------------------------------------------------------
        // Arrange – a mock Converter that performs a no‑op conversion
        // --------------------------------------------------------------------
        Converter converter = Mockito.mock(Converter.class);
        // The real json‑io Converter has a method `convert(Object, Class<?>)`.
        // Stub it to return the original argument unchanged.
        Mockito.when(converter.convert(Mockito.any(), Mockito.any()))
               .thenAnswer(invocation -> invocation.getArgument(0));

        // --------------------------------------------------------------------
        // Act & Assert – no‑arg constructor (argumentValues == null)
        // --------------------------------------------------------------------
        Object noArgInstance = MetaUtils.newInstance(converter, TestClass.class, null);
        assertTrue("Instance should be of type TestClass", noArgInstance instanceof TestClass);
        assertEquals("no-arg", ((TestClass) noArgInstance).getValue());

        // --------------------------------------------------------------------
        // Act & Assert – single‑argument constructor (String)
        // --------------------------------------------------------------------
        Collection<Object> singleArg = new ArrayList<>(Arrays.asList("hello"));
        Object singleArgInstance = MetaUtils.newInstance(converter, TestClass.class, singleArg);
        assertTrue("Instance should be of type TestClass", singleArgInstance instanceof TestClass);
        assertEquals("hello", ((TestClass) singleArgInstance).getValue());

        // --------------------------------------------------------------------
        // Act & Assert – two‑argument constructor (Integer, String)
        // --------------------------------------------------------------------
        Collection<Object> twoArgs = new ArrayList<>(Arrays.asList(5, "world"));
        Object twoArgInstance = MetaUtils.newInstance(converter, TestClass.class, twoArgs);
        assertTrue("Instance should be of type TestClass", twoArgInstance instanceof TestClass);
        // The constructor concatenates the String and the Integer (String first)
        assertEquals("world5", ((TestClass) twoArgInstance).getValue());
    }

    // ------------------------------------------------------------------------
    // Simple POJO used for the test – three constructors with distinct signatures
    // ------------------------------------------------------------------------
    public static class TestClass {
        private final String value;

        public TestClass() {
            this.value = "no-arg";
        }

        public TestClass(String s) {
            this.value = s;
        }

        public TestClass(Integer i, String s) {
            this.value = s + i;
        }

        public String getValue() {
            return value;
        }
    }
}
