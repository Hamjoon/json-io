package com.cedarsoftware.io;

import com.cedarsoftware.io.ObjectResolver;
import com.cedarsoftware.io.JsonReader;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ObjectResolver#readWithFactoryIfExists(Object, Class)}.
 */
public class ObjectResolver_readWithFactoryIfExists_6_SDTest {

    @Test
    public void testReadWithFactoryIfExists() {
        // Arrange – create a resolver and a dummy target type
        ObjectResolver resolver = new ObjectResolver();

        // Dummy class for which we will register a custom reader
        class Dummy {}

        // Create a mock JsonReader that will be invoked by the resolver
        @SuppressWarnings("unchecked")
        JsonReader<Dummy> dummyReader = (JsonReader<Dummy>) Mockito.mock(JsonReader.class);
        Dummy expectedInstance = new Dummy();

        // The reader should return the expectedInstance regardless of the input object
        Mockito.when(dummyReader.read(Mockito.any(), Mockito.eq(Dummy.class)))
               .thenReturn(expectedInstance);

        // Register the mock reader with the resolver
        resolver.registerReader(Dummy.class, dummyReader);

        // Act – invoke the method under test for a type that has a registered reader
        Object actualWithReader = resolver.readWithFactoryIfExists("any input", Dummy.class);

        // Assert – the resolver should have delegated to the reader and returned its result
        assertSame("When a factory exists, the returned object must be the one produced by the factory",
                   expectedInstance, actualWithReader);

        // Act – invoke the method for a type that has no registered reader
        Object actualWithoutReader = resolver.readWithFactoryIfExists("any input", String.class);

        // Assert – the resolver should return null when no factory is found
        assertNull("When no factory exists, the method must return null", actualWithoutReader);
    }
}
