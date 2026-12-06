package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.assertSame;

public class JsonReader_getResolver_5_SBTest {

    @Test
    public void testGetResolver() throws Exception {
        // Arrange – create a mock Resolver
        Resolver mockResolver = Mockito.mock(Resolver.class);

        // Act – instantiate JsonReader (using a simple JSON string) and inject the mock resolver via reflection
        JsonReader reader = new JsonReader("{}");
        Field resolverField = JsonReader.class.getDeclaredField("resolver");
        resolverField.setAccessible(true);
        resolverField.set(reader, mockResolver);

        // Assert – getResolver should return the same instance that was injected
        assertSame("JsonReader#getResolver() should return the resolver that was set", mockResolver, reader.getResolver());
    }
}
