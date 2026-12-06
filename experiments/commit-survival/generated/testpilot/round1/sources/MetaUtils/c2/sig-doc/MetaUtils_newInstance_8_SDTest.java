package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import com.cedarsoftware.io.Converter;
import com.cedarsoftware.io.JsonIoException;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

public class MetaUtils_newInstance_8_SDTest {

    // Simple POJO used for testing constructor selection
    public static class Sample {
        private final String s;
        private final int i;

        public Sample() {
            this.s = "default";
            this.i = 0;
        }

        public Sample(String s, int i) {
            this.s = s;
            this.i = i;
        }

        public String getS() {
            return s;
        }

        public int getI() {
            return i;
        }
    }

    @Test
    public void testNewInstance() {
        // Mock a Converter – MetaUtils does not use it for the simple cases we test
        Converter converter = Mockito.mock(Converter.class);

        // 1️⃣  Provide matching constructor arguments – should pick the (String, int) ctor
        List<Object> args = Arrays.asList("hello", 7);
        Object withArgs = MetaUtils.newInstance(converter, Sample.class, args);
        assertTrue(withArgs instanceof Sample);
        Sample sampleWithArgs = (Sample) withArgs;
        assertEquals("hello", sampleWithArgs.getS());
        assertEquals(7, sampleWithArgs.getI());

        // 2️⃣  Provide an empty collection – should fall back to the no‑arg constructor
        Object withoutArgs = MetaUtils.newInstance(converter, Sample.class, Collections.emptyList());
        assertTrue(withoutArgs instanceof Sample);
        Sample sampleWithoutArgs = (Sample) withoutArgs;
        assertEquals("default", sampleWithoutArgs.getS());
        assertEquals(0, sampleWithoutArgs.getI());

        // 3️⃣  Attempt to instantiate a prohibited class (Process) – should throw JsonIoException
        try {
            MetaUtils.newInstance(converter, Process.class, Collections.emptyList());
            fail("Expected JsonIoException when trying to instantiate a prohibited class");
        } catch (JsonIoException expected) {
            // Expected path – the exception message mentions the prohibited type
            assertThat(expected.getMessage(), org.hamcrest.Matchers.containsString("Process"));
        }
    }
}
