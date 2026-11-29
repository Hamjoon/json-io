package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.JsonReader;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addClassFactory_20_SDTest {

    // A simple class without a no‑arg constructor to force the use of a ClassFactory.
    public static class NoDefaultCtor {
        private final String value;

        public NoDefaultCtor(String value) {
            this.value = value;
        }

        public String getValue() {
            return value;
        }
    }

    @Test
    public void testAddClassFactory() throws Exception {
        // Arrange – create a builder and a factory that can instantiate NoDefaultCtor.
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        JsonReader.ClassFactory factory = new JsonReader.ClassFactory() {
            @Override
            public Object newInstance(Class<?> type, JsonReader jsonReader) {
                return new NoDefaultCtor("created-by-factory");
            }
        };

        // Act – add the factory and capture the returned builder.
        ReadOptionsBuilder returned = builder.addClassFactory(NoDefaultCtor.class, factory);

        // Assert – the method returns the same builder (fluent API).
        assertSame("addClassFactory should return the same builder instance", builder, returned);

        // Use reflection to obtain the internal map that stores class‑factory associations.
        Field mapField = ReadOptionsBuilder.class.getDeclaredField("classFactories");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonReader.ClassFactory> map = (Map<Class<?>, JsonReader.ClassFactory>) mapField.get(builder);

        // Verify that the map contains the entry we added.
        assertNotNull("Internal classFactories map should not be null", map);
        assertTrue("Map should contain the NoDefaultCtor key", map.containsKey(NoDefaultCtor.class));
        assertSame("Factory stored in the map should be the same instance we supplied",
                factory, map.get(NoDefaultCtor.class));
    }
}
