package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;

import java.util.Collections;
import java.util.Enumeration;

import static org.junit.Assert.*;

public class EmptyEnumerationFactory_newInstance_1_SBTest {

    @Test
    public void testNewInstance() {
        // Arrange
        EmptyEnumerationFactory factory = new EmptyEnumerationFactory();
        Class<?> dummyClass = Enumeration.class; // the class argument is irrelevant
        JsonObject dummyJson = null; // not used by the factory
        Resolver dummyResolver = null; // not used by the factory

        // Act
        Object result = factory.newInstance(dummyClass, dummyJson, dummyResolver);

        // Assert: result should be an empty Enumeration
        assertNotNull("Factory should not return null", result);
        assertTrue("Result should be an instance of Enumeration", result instanceof Enumeration);
        @SuppressWarnings("unchecked")
        Enumeration<Object> enumeration = (Enumeration<Object>) result;
        assertFalse("Enumeration should have no elements", enumeration.hasMoreElements());

        // Assert: the returned instance should be the singleton from Collections.emptyEnumeration()
        assertSame("Factory should return the singleton empty enumeration",
                Collections.emptyEnumeration(), enumeration);
    }
}
