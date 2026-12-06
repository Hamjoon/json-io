package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.io.StringReader;

public class JsonReader_getResolver_4_SBTest {

    @Test
    public void testGetResolver() {
        // Arrange – create a mock Resolver and a JsonReader instance
        Resolver mockResolver = Mockito.mock(Resolver.class);
        JsonReader reader = new JsonReader(new StringReader("{}"));

        // Act – set the resolver on the reader
        reader.setResolver(mockResolver);

        // Assert – getResolver should return the same instance that was set
        assertThat(reader.getResolver(), Matchers.sameInstance(mockResolver));
    }
}
