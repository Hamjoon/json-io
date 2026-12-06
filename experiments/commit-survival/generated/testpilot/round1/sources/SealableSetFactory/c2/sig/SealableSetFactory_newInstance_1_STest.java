package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.HashSet;
import java.util.Set;

import static org.junit.Assert.*;

public class SealableSetFactory_newInstance_1_STest {

    @Test
    public void testNewInstance() {
        // Arrange
        SealableSetFactory factory = new SealableSetFactory();
        JsonObject jObj = new JsonObject();               // empty JsonObject – no data needed for creation
        Resolver resolver = Mockito.mock(Resolver.class); // resolver is not used for this simple case

        // Act – concrete Set implementation (HashSet)
        Object concreteResult = factory.newInstance(HashSet.class, jObj, resolver);

        // Assert – concreteResult
        assertNotNull("Factory should not return null for a concrete Set class", concreteResult);
        assertTrue("Result should be a Set", concreteResult instanceof Set);
        assertTrue("Result should be a HashSet", concreteResult instanceof HashSet);
        assertTrue("Newly created Set should be empty", ((Set<?>) concreteResult).isEmpty());

        // Act – interface Set.class (factory should pick a default concrete implementation)
        Object interfaceResult = factory.newInstance(Set.class, jObj, resolver);

        // Assert – interfaceResult
        assertNotNull("Factory should not return null for Set interface", interfaceResult);
        assertTrue("Result should be a Set", interfaceResult instanceof Set);
        // The default concrete type used by SealableSetFactory is HashSet (as per library design)
        assertTrue("Result for Set interface should be a HashSet", interfaceResult instanceof HashSet);
        assertTrue("Newly created Set should be empty", ((Set<?>) interfaceResult).isEmpty());
    }
}
