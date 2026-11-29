package com.cedarsoftware.io;

import com.cedarsoftware.io.ObjectResolver;
import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.options.ReadOptions;
import com.cedarsoftware.io.ReferenceTracker;
import com.cedarsoftware.io.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ObjectResolver#readWithFactoryIfExists(Object, Class)}.
 */
public class ObjectResolver_readWithFactoryIfExists_6_SDTest {

    @Test
    public void testReadWithFactoryIfExists() {
        // Arrange – create a resolver with mocked collaborators
        ReadOptions readOptions = Mockito.mock(ReadOptions.class);
        ReferenceTracker referenceTracker = Mockito.mock(ReferenceTracker.class);
        Converter converter = Mockito.mock(Converter.class);
        ObjectResolver resolver = new ObjectResolver(readOptions, referenceTracker, converter);

        // Dummy class for which we will register a custom reader
        class Dummy {}

        // Create a mock JsonReader that will be invoked by the resolver
        @SuppressWarnings("unchecked")
        JsonReader dummyReader = Mockito.mock(JsonReader.class);
        Dummy expectedInstance = new Dummy();

        // The reader should return the expectedInstance regardless of the input object
        Mockito.when(dummyReader.read(Mockito.any(), Mockito.eq(Dummy.class)))
               .thenReturn(expectedInstance);

        // Register the mock reader with the resolver
        resolver.registerReader(Dummy.class, dummyReader);

        // Act – invoke the method under test for a type that has a registered reader
        Object actualWithReader = resolver.readWithFactoryIfExists("any input", Dummy.class);

        // Assert – the resolver should have delegated to the reader and returned its result
        assertSame(
                "When a factory exists, the returned object must be the one produced by the factory",
                expectedInstance,
                actualWithReader
        );

        // Act – invoke the method for a type that has no registered reader
        Object actualWithoutReader = resolver.readWithFactoryIfExists("any input", String.class);

        // Assert – the resolver should return null when no factory is found
        assertNull(
                "When no factory exists, the method must return null",
                actualWithoutReader
        );
    }
}
