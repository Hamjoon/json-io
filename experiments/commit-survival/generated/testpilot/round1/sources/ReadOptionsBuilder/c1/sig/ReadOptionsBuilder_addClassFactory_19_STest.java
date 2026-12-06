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

    // Dummy factory that creates a Dummy instance
    public static class DummyFactory implements JsonReader.ClassFactory {
        @Override
        public Object newInstance(JsonReader reader, Object parent, String fieldName) {
            return new Dummy();
        }
    }

    @Test
    public void testAddClassFactory() throws Exception {
        // Arrange
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        DummyFactory factory = new DummyFactory();

        // Act
        ReadOptionsBuilder returned = builder.addClassFactory(Dummy.class, factory);

        // Assert that the fluent API returns the same builder instance
        assertSame("addClassFactory should return the same builder instance", builder, returned);

        // Use reflection to inspect the private 'classFactories' map inside the builder
        Field mapField = ReadOptionsBuilder.class.getDeclaredField("classFactories");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonReader.ClassFactory> classFactories =
                (Map<Class<?>, JsonReader.ClassFactory>) mapField.get(builder);

        // Verify that the map contains the entry we added
        assertNotNull("classFactories map should not be null", classFactories);
        assertTrue("classFactories should contain the Dummy class key", classFactories.containsKey(Dummy.class));
        assertSame("The stored factory should be the same instance we added",
                factory, classFactories.get(Dummy.class));
    }
}
