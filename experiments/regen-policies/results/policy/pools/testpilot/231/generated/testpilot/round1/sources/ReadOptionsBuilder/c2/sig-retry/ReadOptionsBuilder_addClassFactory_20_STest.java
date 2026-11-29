package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.JsonReader;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.Map;
import org.mockito.Mockito;

/**
 * Tests for {@link ReadOptionsBuilder#addClassFactory(Class, JsonReader.ClassFactory)}.
 */
public class ReadOptionsBuilder_addClassFactory_20_STest {

    // A simple dummy class used only for the test.
    private static class Dummy {}

    @Test
    public void testAddClassFactory() throws Exception {
        // Arrange: create a builder and a mock factory.
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        @SuppressWarnings("unchecked")
        JsonReader.ClassFactory mockFactory = Mockito.mock(JsonReader.ClassFactory.class);

        // Act: add the factory for Dummy.class.
        ReadOptionsBuilder returned = builder.addClassFactory(Dummy.class, mockFactory);

        // Assert: the builder returns itself (fluent API).
        assertSame("addClassFactory should return the same builder instance", builder, returned);

        // Use reflection to inspect the private map that stores class factories.
        Field mapField = ReadOptionsBuilder.class.getDeclaredField("classFactories");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonReader.ClassFactory> factories =
                (Map<Class<?>, JsonReader.ClassFactory>) mapField.get(builder);

        // Verify that the map contains the entry we added.
        assertNotNull("Internal classFactories map should not be null", factories);
        assertTrue("classFactories should contain the Dummy class key", factories.containsKey(Dummy.class));
        assertSame("The stored factory should be the same instance that was added",
                mockFactory, factories.get(Dummy.class));
    }
}
