package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.JsonReader;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

/**
 * Tests for {@link ReadOptionsBuilder#addPermanentClassFactory(Class, JsonReader.ClassFactory)}.
 */
public class ReadOptionsBuilder_addPermanentClassFactory_2_SBTest {

    @Test
    public void testAddPermanentClassFactory() throws Exception {
        // ----- arrange -------------------------------------------------------
        // a dummy class to use as the key in the factory map
        class Dummy {}

        // two distinct mock factories so we can verify replacement semantics
        JsonReader.ClassFactory factory1 = Mockito.mock(JsonReader.ClassFactory.class);
        JsonReader.ClassFactory factory2 = Mockito.mock(JsonReader.ClassFactory.class);

        // obtain the private static map that stores the permanent factories
        Field mapField = ReadOptionsBuilder.class.getDeclaredField("BASE_CLASS_FACTORIES");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonReader.ClassFactory> factoryMap =
                (Map<Class<?>, JsonReader.ClassFactory>) mapField.get(null);

        // make sure the map is clean for our Dummy class
        factoryMap.remove(Dummy.class);
        assertFalse("Pre‑condition: map must not contain Dummy before test", factoryMap.containsKey(Dummy.class));

        // ----- act -----------------------------------------------------------
        // add the first factory
        ReadOptionsBuilder.addPermanentClassFactory(Dummy.class, factory1);

        // ----- assert --------------------------------------------------------
        // the map should now contain the entry and the value must be the exact factory we added
        assertTrue("Factory map should contain Dummy after first addition", factoryMap.containsKey(Dummy.class));
        assertSame("Stored factory must be the first factory instance", factory1, factoryMap.get(Dummy.class));

        // add a second factory for the same class – it should replace the previous one
        ReadOptionsBuilder.addPermanentClassFactory(Dummy.class, factory2);
        assertSame("Stored factory must be replaced by the second factory instance", factory2, factoryMap.get(Dummy.class));
    }
}
