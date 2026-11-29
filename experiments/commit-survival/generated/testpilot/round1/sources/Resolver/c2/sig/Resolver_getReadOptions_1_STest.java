package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.JsonReader.MissingFieldHandler;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;

import static org.junit.Assert.assertSame;

/**
 * Tests for {@link Resolver#getReadOptions()}.
 */
public class Resolver_getReadOptions_1_STest {

    @Test
    public void testGetReadOptions() {
        // Arrange – create a custom MissingFieldHandler and put it into ReadOptions
        MissingFieldHandler handler = new MissingFieldHandler() {
            @Override
            public void handleMissingField(JsonObject jsonObject, String fieldName, Object target) {
                // intentionally left blank for the test
            }
        };

        JsonReader.ReadOptions options = new JsonReader.ReadOptions();
        options.setMissingFieldHandler(handler);

        // Act – create a Resolver with the supplied ReadOptions
        Resolver resolver = new Resolver(options);

        // Assert – the resolver returns the exact same ReadOptions instance
        assertSame("Resolver should return the same ReadOptions instance it was constructed with",
                options, resolver.getReadOptions());

        // Additionally verify that the handler inside the returned options is the one we set
        assertSame("The MissingFieldHandler inside the returned ReadOptions should be the one supplied",
                handler, resolver.getReadOptions().getMissingFieldHandler());
    }
}
