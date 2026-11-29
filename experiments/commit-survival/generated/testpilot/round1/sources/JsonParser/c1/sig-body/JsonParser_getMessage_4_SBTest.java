package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonParser;
import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.lang.reflect.Proxy;

/**
 * Tests the {@code JsonParser#getMessage(String)} method.
 */
public class JsonParser_getMessage_4_SBTest {

    @Test
    public void testGetMessage() throws Exception {
        // Create a JsonParser instance (uses the default constructor)
        JsonParser parser = new JsonParser();

        // Obtain the private 'input' field that JsonParser uses to build its messages
        Field inputField = JsonParser.class.getDeclaredField("input");
        inputField.setAccessible(true);
        Class<?> inputClass = inputField.getType();   // the type of the field (interface or class)

        // Build a simple proxy that implements the required methods:
        //   int getLine()
        //   int getCol()
        //   String getLastSnippet()
        Object proxyInput = Proxy.newProxyInstance(
                inputClass.getClassLoader(),
                new Class<?>[]{inputClass},
                (proxy, method, args) -> {
                    switch (method.getName()) {
                        case "getLine":      return 42;
                        case "getCol":       return 7;
                        case "getLastSnippet": return "last‑snippet";
                        default:             return null;
                    }
                });

        // Inject the proxy into the parser instance
        inputField.set(parser, proxyInput);

        // Call the method under test
        String result = parser.getMessage("my error");

        // Expected format:  msg + "\nline: " + line + ", col: " + col + "\n" + snippet
        String expected = "my error\nline: 42, col: 7\nlast‑snippet";

        assertEquals("The formatted message should contain the supplied text and the injected line/col/snippet values.",
                     expected, result);
    }
}
