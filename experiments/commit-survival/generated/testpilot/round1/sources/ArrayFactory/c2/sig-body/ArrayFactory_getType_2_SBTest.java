package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.factory.ArrayFactory;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link ArrayFactory#getType()}.
 */
public class ArrayFactory_getType_2_SBTest {

    @Test
    public void testGetType() {
        // Test with an object array type
        ArrayFactory objectArrayFactory = new ArrayFactory(String[].class);
        Class<?> objectArrayType = objectArrayFactory.getType();
        assertThat("The type returned should be String[].class", objectArrayType,
                Matchers.sameInstance(String[].class));

        // Test with a primitive array type
        ArrayFactory primitiveArrayFactory = new ArrayFactory(int[].class);
        Class<?> primitiveArrayType = primitiveArrayFactory.getType();
        assertThat("The type returned should be int[].class", primitiveArrayType,
                Matchers.sameInstance(int[].class));
    }
}
