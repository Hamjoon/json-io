package com.cedarsoftware.io;

import org.junit.Test;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class ObjectResolver_readWithFactoryIfExists_6_STest {

    @Test
    public void testReadWithFactoryIfExists() throws Exception {
        // Arrange: create an ObjectResolver instance using the constructor that requires three arguments.
        // The actual values are not needed for this test because the protected method under test does
        // not use them when the supplied object is null or when no factory is applicable.
        ObjectResolver resolver = new ObjectResolver(null, null, null);

        // Obtain the protected method via reflection
        Method readWithFactoryIfExists = ObjectResolver.class
                .getDeclaredMethod("readWithFactoryIfExists", Object.class, Class.class);
        readWithFactoryIfExists.setAccessible(true);

        // Act & Assert 1: when the supplied object is null the method should return null
        Object nullResult = readWithFactoryIfExists.invoke(resolver, null, null);
        assertNull("When the input object is null the resolver must return null", nullResult);

        // Act & Assert 2: when no factory exists for the supplied type the original object must be returned unchanged
        String original = "sample string";
        Object returned = readWithFactoryIfExists.invoke(resolver, original, String.class);
        assertSame("When no factory is applicable the original object should be returned unchanged",
                original, returned);
    }
}
