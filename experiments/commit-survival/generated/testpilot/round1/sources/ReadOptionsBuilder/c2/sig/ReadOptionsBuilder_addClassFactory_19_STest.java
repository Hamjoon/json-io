package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.JsonReader;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addClassFactory_19_STest {

    // Simple dummy class used for the test
    public static class Dummy {}

    @Test
    public void testAddClassFactory() throws Exception {
        // Arrange – create a dummy factory that simply returns a new Dummy instance
        JsonReader.ClassFactory dummyFactory = new JsonReader.ClassFactory() {
            @Override
            public Object newInstance(JsonReader reader) {
                return new Dummy();
            }
        };

        // Act – add the factory to the builder and build the options
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.addClassFactory(Dummy.class, dummyFactory);
        Object readOptions = builder.build(); // the concrete type is ReadOptions (package‑private)

        // Assert – the built options must contain the factory we added
        // The ReadOptions class stores the factories in a private field named "classFactories"
        Field factoriesField = readOptions.getClass().getDeclaredField("classFactories");
        factoriesField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonReader.ClassFactory> factoriesMap =
                (Map<Class<?>, JsonReader.ClassFactory>) factoriesField.get(readOptions);

        assertNotNull("Class factories map should not be null", factoriesMap);
        assertTrue("Factories map should contain the Dummy class", factoriesMap.containsKey(Dummy.class));
        assertSame("Factory stored for Dummy should be the same instance we added",
                dummyFactory, factoriesMap.get(Dummy.class));
    }
}
