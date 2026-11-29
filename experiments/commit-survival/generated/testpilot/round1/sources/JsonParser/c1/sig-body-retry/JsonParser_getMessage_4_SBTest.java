package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;

import java.io.StringReader;
import java.lang.reflect.Proxy;

import static org.junit.Assert.assertEquals;

/**
 * Tests the {@code JsonParser#getMessage(String)} method.
 */
public class JsonParser_getMessage_4_SBTest {

    @Test
    public void testGetMessage() throws Exception {
        /* -----------------------------------------------------------------
         *  1. Create a FastReader that returns the line/col/snippet values we
         *     want to see in the formatted message.  We subclass FastReader
         *     (it is a concrete class in json‑io) and override the three
         *     accessor methods.
         * ----------------------------------------------------------------- */
        FastReader fakeReader = new FastReader(new StringReader("")) {
            @Override public int getLine()          { return 42; }
            @Override public int getCol()           { return 7; }
            @Override public String getLastSnippet(){ return "last‑snippet"; }
        };

        /* -----------------------------------------------------------------
         *  2. JsonParser also needs a Resolver.  The resolver is only used
         *     for type‑resolution during parsing, which we do not exercise
         *     here, so a dynamic proxy that returns null for every method
         *     is sufficient.
         * ----------------------------------------------------------------- */
        Resolver fakeResolver = (Resolver) Proxy.newProxyInstance(
                Resolver.class.getClassLoader(),
                new Class<?>[]{Resolver.class},
                (proxy, method, args) -> null);

        // 3. Build the parser with the fake FastReader and Resolver.
        JsonParser parser = new JsonParser(fakeReader, fakeResolver);

        // 4. Invoke the method under test.
        String result = parser.getMessage("my error");

        // 5. Verify the formatted message.
        String expected = "my error\nline: 42, col: 7\nlast‑snippet";
        assertEquals("The formatted message should contain the supplied text and the injected line/col/snippet values.",
                     expected, result);
    }
}
