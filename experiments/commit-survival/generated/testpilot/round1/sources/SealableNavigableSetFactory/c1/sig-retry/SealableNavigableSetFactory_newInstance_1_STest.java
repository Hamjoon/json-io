package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.NavigableSet;
import java.util.TreeSet;

import static org.junit.Assert.*;

public class SealableNavigableSetFactory_newInstance_1_STest {

    @Test
    public void testNewInstance() {
        // Arrange
        Resolver resolver = Mockito.mock(Resolver.class);
        JsonObject jsonObject = new JsonObject();               // empty JsonObject – no special data needed
        SealableNavigableSetFactory factory = new SealableNavigableSetFactory();

        // Act
        Object result = factory.newInstance(TreeSet.class, jsonObject, resolver);

        // Assert – type and initial state
        assertTrue("Factory should return a NavigableSet", result instanceof NavigableSet);
        NavigableSet<?> set = (NavigableSet<?>) result;
        assertTrue("Newly created set must be empty", set.isEmpty());

        // Assert – resolver interaction
        // The Resolver#reference method accepts an Object, so we verify the call with any() (or cast to Object)
        Mockito.verify(resolver, Mockito.times(1)).reference(Mockito.any());
    }
}
