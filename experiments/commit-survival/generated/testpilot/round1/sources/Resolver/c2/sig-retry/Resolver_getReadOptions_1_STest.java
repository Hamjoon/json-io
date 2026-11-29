package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.JsonReader.MissingFieldHandler;
import org.junit.Test;

import static org.junit.Assert.assertSame;

/**
 * Tests for {@link Resolver#getReadOptions()}.
 */
public class Resolver_getReadOptions_1_STest {

    @Test
    public void testGetReadOptions() {
        // Arrange – create a custom MissingFieldHandler and put it into Options
        MissingFieldHandler handler = new MissingFieldHandler() {
            @Override
            public void fieldMissing(Object jsonObject, String fieldName, Object target) {
                // intentionally left blank for the test
            }
        };

        JsonReader.Options options = new JsonReader.Options();
        options.setMissingFieldHandler(handler);

        // Act – create a concrete Resolver with the supplied Options
        Resolver resolver = new Resolver(options) {
            @Override
            public Class resolveClass(String className) {
                // not needed for this test
                return null;
            }

            @Override
            public Object resolveObject(Object obj, String className) {
                // not needed for this test
                return obj;
            }

            @Override
            public Enum resolveEnum(Class enumClass, String enumName) {
                // not needed for this test
                return null;
            }
        };

        // Assert – the resolver returns the exact same Options instance
        assertSame(
                "Resolver should return the same Options instance it was constructed with",
                options,
                resolver.getReadOptions()
        );

        // Additionally verify that the handler inside the returned options is the one we set
        assertSame(
                "The MissingFieldHandler inside the returned Options should be the one supplied",
                handler,
                resolver.getReadOptions().getMissingFieldHandler()
        );
    }
}
