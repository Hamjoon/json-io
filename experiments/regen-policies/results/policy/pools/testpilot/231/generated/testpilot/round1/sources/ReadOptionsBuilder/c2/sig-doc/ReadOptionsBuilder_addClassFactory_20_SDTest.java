package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.JsonReader;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ReadOptionsBuilder_addClassFactory_20_SDTest {

    // Simple POJO used for the test
    public static class Dummy {
        public String value = "dummy";
    }

    @Test
    public void testAddClassFactory() {
        // Arrange – create a mock ClassFactory that returns a new Dummy instance
        @SuppressWarnings("unchecked")
        JsonReader.ClassFactory<Dummy> mockFactory = mock(JsonReader.ClassFactory.class);
        Dummy dummyInstance = new Dummy();
        when(mockFactory.newInstance(Dummy.class)).thenReturn(dummyInstance);

        // Act – add the factory to the builder and build the ReadOptions
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ReadOptionsBuilder returnedBuilder = builder.addClassFactory(Dummy.class, mockFactory);
        ReadOptions options = builder.build();

        // Assert – the builder returns itself for chaining
        assertSame("addClassFactory should return the same builder instance", builder, returnedBuilder);

        // Assert – the factory can be retrieved from the built ReadOptions
        JsonReader.ClassFactory<?> retrievedFactory = options.getClassFactory(Dummy.class);
        assertNotNull("Factory should be present in ReadOptions", retrievedFactory);
        assertSame("Retrieved factory must be the same instance that was added", mockFactory, retrievedFactory);

        // Assert – invoking the factory yields the expected Dummy object
        Object created = retrievedFactory.newInstance(Dummy.class);
        assertSame("Factory should create the dummy instance supplied by the mock", dummyInstance, created);
    }
}
