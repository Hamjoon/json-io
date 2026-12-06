package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.JsonReader;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addPermanentClassFactory_2_STest {

    // simple dummy class used for the test
    public static class Dummy {}

    @Test
    public void testAddPermanentClassFactory() throws Exception {
        // arrange
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // JsonReader.ClassFactory is not a functional interface, so we use an anonymous class
        JsonReader.ClassFactory factory = new JsonReader.ClassFactory() {
            @Override
            public Object newInstance(JsonReader reader, Class<?> type) {
                return new Dummy();
            }
        };

        // act
        builder.addPermanentClassFactory(Dummy.class, factory);

        // reflectively obtain the internal map that stores permanent factories
        Field mapField = ReadOptionsBuilder.class.getDeclaredField("permanentClassFactories");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonReader.ClassFactory> map =
                (Map<Class<?>, JsonReader.ClassFactory>) mapField.get(builder);

        // assert
        assertNotNull("The permanentClassFactories map should not be null", map);
        assertTrue("The map should contain the Dummy class as a key", map.containsKey(Dummy.class));
        assertSame("The stored factory should be the same instance that was added",
                factory, map.get(Dummy.class));
    }
}
