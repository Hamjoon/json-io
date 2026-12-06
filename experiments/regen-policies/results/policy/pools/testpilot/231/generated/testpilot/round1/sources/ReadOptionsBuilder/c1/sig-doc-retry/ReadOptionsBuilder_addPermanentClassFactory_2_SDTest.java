package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.JsonReader;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addPermanentClassFactory_2_SDTest {

    /** Simple POJO used only for the test. */
    public static class Dummy {
        public String value = "dummy";
    }

    @Test
    public void testAddPermanentClassFactory() throws Exception {
        // -----------------------------------------------------------------
        // Arrange – create a factory that will be associated with Dummy.class
        // -----------------------------------------------------------------
        JsonReader.ClassFactory dummyFactory = new JsonReader.ClassFactory() {
            @Override
            public Object newInstance(JsonReader reader, Map<String, Object> map) {
                return new Dummy();
            }
        };

        // -----------------------------------------------------------------
        // Act – register the factory via the static method under test
        // -----------------------------------------------------------------
        ReadOptionsBuilder.addPermanentClassFactory(Dummy.class, dummyFactory);

        // -----------------------------------------------------------------
        // Assert – the factory must be stored in the internal static map.
        // The map is private; we reach it via reflection.
        // -----------------------------------------------------------------
        Field f = ReadOptionsBuilder.class.getDeclaredField("permanentClassFactories");
        f.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonReader.ClassFactory> map =
                (Map<Class<?>, JsonReader.ClassFactory>) f.get(null); // static field, instance = null

        assertNotNull("The permanentClassFactories map should not be null", map);
        assertTrue("The map should contain the Dummy class as a key", map.containsKey(Dummy.class));
        assertSame("The stored factory must be the same instance that was added",
                dummyFactory, map.get(Dummy.class));
    }
}
