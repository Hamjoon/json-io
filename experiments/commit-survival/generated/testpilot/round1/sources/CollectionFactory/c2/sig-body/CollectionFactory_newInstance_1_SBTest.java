package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonIoException;
import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.LinkedHashSet;
import java.util.LinkedList;
import java.util.Queue;
import java.util.List;
import java.util.NavigableSet;
import java.util.SortedSet;
import java.util.Set;
import java.util.Collection;
import java.util.TreeSet;

/**
 * Tests for {@link CollectionFactory#newInstance(Class, JsonObject, Resolver)}.
 */
public class CollectionFactory_newInstance_1_SBTest {

    @Test
    public void testNewInstance() {
        // Arrange
        CollectionFactory factory = new CollectionFactory();
        JsonObject dummyJson = new JsonObject();                     // content is irrelevant for this factory
        Resolver dummyResolver = Mockito.mock(Resolver.class);      // also irrelevant

        // Expected mapping of interface -> concrete implementation
        Class<?>[] interfaces = {
                Deque.class,
                Queue.class,
                List.class,
                NavigableSet.class,
                SortedSet.class,
                Set.class,
                Collection.class
        };
        Class<?>[] expectedImpl = {
                ArrayDeque.class,
                LinkedList.class,
                ArrayList.class,
                TreeSet.class,
                TreeSet.class,
                LinkedHashSet.class,
                ArrayList.class
        };

        // Act & Assert for each supported collection type
        for (int i = 0; i < interfaces.length; i++) {
            Object result = factory.newInstance(interfaces[i], dummyJson, dummyResolver);
            assertNotNull("Result should not be null for " + interfaces[i].getSimpleName(), result);
            assertThat("Incorrect implementation for " + interfaces[i].getSimpleName(),
                    result, Matchers.instanceOf(expectedImpl[i]));
        }

        // Verify that an unsupported class triggers the expected exception
        try {
            factory.newInstance(String.class, dummyJson, dummyResolver);
            fail("Expected JsonIoException for unsupported class");
        } catch (JsonIoException e) {
            assertThat(e.getMessage(),
                    Matchers.containsString("CollectionFactory handed Class for which it was not expecting"));
        }
    }
}
