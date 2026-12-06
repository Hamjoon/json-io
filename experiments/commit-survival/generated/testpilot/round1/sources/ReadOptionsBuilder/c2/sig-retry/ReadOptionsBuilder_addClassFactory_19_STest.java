package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.JsonReader;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Proxy;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addClassFactory_19_STest {

    // Simple dummy class used for the test
    public static class Dummy {}

    @Test
    public void testAddClassFactory() throws Exception {
        // Arrange – create a dummy factory that simply returns a new Dummy instance.
        // We use a dynamic proxy so we do not need to know the exact method signature
        // of JsonReader.ClassFactory (it may change between library versions).
        JsonReader.ClassFactory dummyFactory = (JsonReader.ClassFactory) Proxy.newProxyInstance(
                JsonReader.ClassFactory.class.getClassLoader(),
                new Class[]{JsonReader.ClassFactory.class},
                (proxy, method, args) -> {
                    // The factory interface is expected to have a method that creates an instance.
                    // Whatever the method name or parameters, we return a new Dummy.
                    if ("newInstance".equals(method.getName())) {
                        return new Dummy();
                    }
                    // For any other method (e.g., default methods) just return the default value.
                    return null;
                });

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
