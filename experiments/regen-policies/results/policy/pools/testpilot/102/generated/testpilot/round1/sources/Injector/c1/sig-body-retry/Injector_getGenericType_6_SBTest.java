package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Injector;
import com.cedarsoftware.io.JsonIoException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.List;

/**
 * Tests for {@link Injector#getGenericType()}.
 */
public class Injector_getGenericType_6_SBTest {

    @Test
    public void testGetGenericType() throws Exception {
        // Arrange: a class with a generic field
        class TestClass {
            public List<String> list;
        }

        Field field = TestClass.class.getField("list");

        // The Injector class does not have a simple (Field) constructor.
        // Use the constructor that accepts (Field, Object, String, String) – the extra
        // arguments are not needed for getGenericType(), so we pass nulls.
        Injector injector = new Injector(field, null, null, null);

        // Act: retrieve the generic type via the Injector
        Type genericType = injector.getGenericType();

        // Assert: the type should be a ParameterizedType representing List<String>
        assertTrue("Returned type should be a ParameterizedType", genericType instanceof ParameterizedType);
        ParameterizedType pType = (ParameterizedType) genericType;

        assertEquals("Raw type should be List", List.class, pType.getRawType());

        Type[] actualArgs = pType.getActualTypeArguments();
        assertEquals("List should have exactly one type argument", 1, actualArgs.length);
        assertEquals("Type argument should be String", String.class, actualArgs[0]);
    }
}
