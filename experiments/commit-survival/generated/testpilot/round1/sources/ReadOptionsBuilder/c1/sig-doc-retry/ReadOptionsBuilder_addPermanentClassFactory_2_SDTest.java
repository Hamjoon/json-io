package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.JsonReader;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addPermanentClassFactory_2_SDTest {

    @Test
    public void testAddPermanentClassFactory() throws Exception {
        // ----- arrange -------------------------------------------------------
        // a dummy class for which we will register a factory
        class Dummy {}

        // a simple factory that just creates a new Dummy instance
        JsonReader.ClassFactory factory = new JsonReader.ClassFactory() {
            @Override
            public Object newInstance(Class<?> type, Map<String, Object> map) {
                return new Dummy();
            }
        };

        // obtain the private static map that holds the permanent factories
        Field factoriesField = ReadOptionsBuilder.class.getDeclaredField("permanentClassFactories");
        factoriesField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonReader.ClassFactory> factories =
                (Map<Class<?>, JsonReader.ClassFactory>) factoriesField.get(null);

        // make sure the map is clean for our test key
        factories.remove(Dummy.class);

        // ----- act -----------------------------------------------------------
        ReadOptionsBuilder.addPermanentClassFactory(Dummy.class, factory);

        // ----- assert --------------------------------------------------------
        assertTrue("Factory map should contain the Dummy class after registration",
                factories.containsKey(Dummy.class));
        assertSame("The stored factory must be the same instance that was added",
                factory, factories.get(Dummy.class));

        // ----- cleanup -------------------------------------------------------
        factories.remove(Dummy.class);
    }
}
