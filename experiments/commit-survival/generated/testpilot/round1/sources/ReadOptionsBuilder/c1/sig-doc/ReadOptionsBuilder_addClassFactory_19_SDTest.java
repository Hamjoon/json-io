package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.JsonReader;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ReadOptionsBuilder#addClassFactory(Class, JsonReader.ClassFactory)}.
 */
public class ReadOptionsBuilder_addClassFactory_19_SDTest {

    @Test
    public void testAddClassFactory() {
        // Arrange – create a builder and a mock factory
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        @SuppressWarnings("unchecked")
        JsonReader.ClassFactory mockFactory = Mockito.mock(JsonReader.ClassFactory.class);

        // Act – register the factory for a specific class
        builder.addClassFactory(String.class, mockFactory);
        ReadOptions options = builder.build();

        // Assert – the built ReadOptions must return the same factory for the class
        JsonReader.ClassFactory retrieved = options.getClassFactory(String.class);
        assertSame("The factory retrieved from ReadOptions should be the one that was added",
                mockFactory, retrieved);
    }
}
