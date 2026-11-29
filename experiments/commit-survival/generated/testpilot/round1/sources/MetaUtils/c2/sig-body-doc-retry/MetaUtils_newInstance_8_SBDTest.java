package com.cedarsoftware.io;

import com.cedarsoftware.util.io.Converter;
import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

public class MetaUtils_newInstance_8_SBDTest {

    /** Simple class with several constructors to exercise constructor matching and caching. */
    public static class Sample {
        public final int num;
        public final String str;

        public Sample() {
            this.num = -1;
            this.str = "no-arg";
        }

        public Sample(String s) {
            this.num = -1;
            this.str = s;
        }

        public Sample(int i, String s) {
            this.num = i;
            this.str = s;
        }
    }

    @Test
    public void testNewInstance() {
        // Arrange
        Converter converter = Mockito.mock(Converter.class);

        // 1️⃣  Use argument list that matches the (int, String) constructor.
        List<Object> args = new ArrayList<>();
        args.add(42);
        args.add("hello");

        Object o1 = MetaUtils.newInstance(converter, Sample.class, args);
        assertTrue(o1 instanceof Sample);
        Sample s1 = (Sample) o1;
        assertEquals(42, s1.num);
        assertEquals("hello", s1.str);

        // 2️⃣  Call again with the same arguments – should hit the cache and produce an equivalent object.
        Object o2 = MetaUtils.newInstance(converter, Sample.class, args);
        assertTrue(o2 instanceof Sample);
        Sample s2 = (Sample) o2;
        assertEquals(42, s2.num);
        assertEquals("hello", s2.str);

        // 3️⃣  Pass null for argumentValues – should fall back to the no‑arg constructor.
        Object o3 = MetaUtils.newInstance(converter, Sample.class, null);
        assertTrue(o3 instanceof Sample);
        Sample s3 = (Sample) o3;
        assertEquals(-1, s3.num);
        assertEquals("no-arg", s3.str);

        // 4️⃣  Verify that attempting to instantiate a prohibited class throws IllegalArgumentException.
        try {
            MetaUtils.newInstance(converter, ProcessBuilder.class, Collections.emptyList());
            fail("Expected IllegalArgumentException for ProcessBuilder");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }

        // 5️⃣  Verify that an empty argument list still selects the best constructor (the no‑arg one here).
        Object o4 = MetaUtils.newInstance(converter, Sample.class, Collections.emptyList());
        assertTrue(o4 instanceof Sample);
        Sample s4 = (Sample) o4;
        assertEquals(-1, s4.num);
        assertEquals("no-arg", s4.str);
    }
}
