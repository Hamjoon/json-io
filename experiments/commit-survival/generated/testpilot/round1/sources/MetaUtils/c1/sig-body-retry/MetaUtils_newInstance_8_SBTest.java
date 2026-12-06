package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import com.cedarsoftware.io.Converter;
import org.junit.Test;
import java.util.Collection;
import java.util.Collections;
import java.util.ArrayList;
import static org.junit.Assert.*;

public class MetaUtils_newInstance_8_SBTest {

    /** Simple POJO used for the test. */
    public static class TestClass {
        public String value;

        public TestClass() {
            this.value = "default";
        }

        public TestClass(String s) {
            this.value = s;
        }

        public TestClass(int i) {
            this.value = String.valueOf(i);
        }
    }

    /** Minimal Converter implementation – just returns the supplied object unchanged. */
    public static class DummyConverter implements Converter {
        @Override
        public Object read(Object o, Class<?> type) {
            return o;
        }

        @Override
        public Object write(Object o, Class<?> type) {
            return o;
        }
    }

    @Test
    public void testNewInstance() {
        DummyConverter converter = new DummyConverter();

        // 1️⃣  No‑arg constructor path (argumentValues == null)
        Object noArgInstance = MetaUtils.newInstance(converter, TestClass.class, null);
        assertTrue(noArgInstance instanceof TestClass);
        assertEquals("default", ((TestClass) noArgInstance).value);

        // 2️⃣  Single‑argument constructor path (String argument)
        Collection<Object> stringArg = new ArrayList<>(Collections.singletonList("hello"));
        Object stringArgInstance = MetaUtils.newInstance(converter, TestClass.class, stringArg);
        assertTrue(stringArgInstance instanceof TestClass);
        assertEquals("hello", ((TestClass) stringArgInstance).value);

        // 3️⃣  Single‑argument constructor path (int argument)
        Collection<Object> intArg = new ArrayList<>(Collections.singletonList(42));
        Object intArgInstance = MetaUtils.newInstance(converter, TestClass.class, intArg);
        assertTrue(intArgInstance instanceof TestClass);
        assertEquals("42", ((TestClass) intArgInstance).value);
    }
}
