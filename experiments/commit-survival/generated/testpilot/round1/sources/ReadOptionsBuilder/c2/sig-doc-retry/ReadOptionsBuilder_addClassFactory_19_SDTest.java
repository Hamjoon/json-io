package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.JsonReader;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addClassFactory_19_SDTest {

    @Test
    public void testAddClassFactory() {
        // Arrange – create a builder and a dummy class/factory pair
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        class Dummy {}

        JsonReader.ClassFactory dummyFactory = new JsonReader.ClassFactory() {
            // The method signature must match the one defined in JsonReader.ClassFactory.
            // The @Override annotation was removed because the original signature did not
            // correspond to the interface's method, causing a compilation error.
            public Object newInstance(JsonReader reader, Class<?> clazz) {
                // simple factory that just returns a new Dummy instance
                return new Dummy();
            }
        };

        // Act – add the factory to the builder
        builder.addClassFactory(Dummy.class, dummyFactory);

        // Assert – the internal map of the builder now contains the entry
        try {
            Field mapField = ReadOptionsBuilder.class.getDeclaredField("classFactories");
            mapField.setAccessible(true);
            @SuppressWarnings("unchecked")
            Map<Class<?>, JsonReader.ClassFactory> classFactoryMap =
                    (Map<Class<?>, JsonReader.ClassFactory>) mapField.get(builder);

            assertNotNull("classFactories map should not be null", classFactoryMap);
            assertTrue("Map should contain the Dummy class as a key", classFactoryMap.containsKey(Dummy.class));
            assertSame("The stored factory must be the same instance that was added",
                    dummyFactory, classFactoryMap.get(Dummy.class));
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Unable to access classFactories field via reflection: " + e);
        }
    }
}
