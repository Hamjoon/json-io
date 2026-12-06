package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.JsonReader;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addPermanentClassFactory_2_SBDTest {

    /** Simple class with a private constructor – used to prove the factory is stored correctly. */
    public static class DummyClass {
        private int value;

        private DummyClass() { }

        public int getValue() {
            return value;
        }

        public void setValue(int v) {
            this.value = v;
        }
    }

    @Test
    public void testAddPermanentClassFactory() throws Exception {
        // -----------------------------------------------------------------
        // Arrange – create a factory that can instantiate DummyClass from a map
        // -----------------------------------------------------------------
        JsonReader.ClassFactory factory = (map, type) -> {
            DummyClass d = new DummyClass();
            Object v = map.get("value");
            if (v instanceof Number) {
                d.setValue(((Number) v).intValue());
            }
            return d;
        };

        // -----------------------------------------------------------------
        // Act – register the factory via the static method under test
        // -----------------------------------------------------------------
        ReadOptionsBuilder.addPermanentClassFactory(DummyClass.class, factory);

        // -----------------------------------------------------------------
        // Assert – use reflection to inspect the private static map that holds the factories
        // -----------------------------------------------------------------
        Field f = ReadOptionsBuilder.class.getDeclaredField("BASE_CLASS_FACTORIES");
        f.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonReader.ClassFactory> map = (Map<Class<?>, JsonReader.ClassFactory>) f.get(null);

        assertNotNull("BASE_CLASS_FACTORIES map should not be null", map);
        assertTrue("Map should contain the DummyClass key after registration", map.containsKey(DummyClass.class));
        assertSame("The stored factory must be the same instance that was registered",
                factory, map.get(DummyClass.class));

        // -----------------------------------------------------------------
        // Clean‑up – remove the entry so other tests are not affected
        // -----------------------------------------------------------------
        map.remove(DummyClass.class);
    }
}
