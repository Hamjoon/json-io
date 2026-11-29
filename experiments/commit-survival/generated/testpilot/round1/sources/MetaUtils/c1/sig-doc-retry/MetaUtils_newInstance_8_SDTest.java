package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import com.cedarsoftware.io.Converter;               // <-- added import
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

public class MetaUtils_newInstance_8_SDTest {

    /** Simple class with a two‑argument constructor. */
    public static class TestClass {
        public final String str;
        public final int num;

        public TestClass(String str, int num) {
            this.str = str;
            this.num = num;
        }
    }

    /** Class that only has a no‑arg constructor. */
    public static class NoArgClass {
        public boolean created = false;

        public NoArgClass() {
            this.created = true;
        }
    }

    @Test
    public void testNewInstance() {
        // -------------------------------------------------
        // Arrange – a mocked Converter (MetaUtils does not use it
        // for the simple constructor‑matching path we are testing)
        // -------------------------------------------------
        Converter converter = Mockito.mock(Converter.class);

        // -------------------------------------------------
        // Act – create an instance of TestClass using argument values
        // -------------------------------------------------
        List<Object> args = Arrays.asList("hello", 7);
        Object result = MetaUtils.newInstance(converter, TestClass.class, args);

        // -------------------------------------------------
        // Assert – the returned object is a TestClass with the
        // expected field values
        // -------------------------------------------------
        assertTrue("Result should be an instance of TestClass", result instanceof TestClass);
        TestClass tc = (TestClass) result;
        assertEquals("hello", tc.str);
        assertEquals(7, tc.num);

        // -------------------------------------------------
        // Act – create an instance of NoArgClass with an empty argument list
        // -------------------------------------------------
        Object result2 = MetaUtils.newInstance(converter, NoArgClass.class, Collections.emptyList());

        // -------------------------------------------------
        // Assert – the no‑arg constructor was used and the flag is set
        // -------------------------------------------------
        assertTrue("Result should be an instance of NoArgClass", result2 instanceof NoArgClass);
        NoArgClass nac = (NoArgClass) result2;
        assertTrue("No‑arg constructor should have set created to true", nac.created);
    }
}
