package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonIoException;
import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.LinkedHashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;
import java.util.Set;
import java.util.SortedSet;
import java.util.NavigableSet;
import java.util.Collection;
import java.util.TreeSet;

/**
 * Tests for {@link CollectionFactory#newInstance(Class, JsonObject, Resolver)}.
 */
public class CollectionFactory_newInstance_1_SBTest {

    @Test
    public void testNewInstance() {
        CollectionFactory factory = new CollectionFactory();
        JsonObject dummy = new JsonObject(); // content is irrelevant for this factory
        Resolver resolver = null; // not used by the method

        // Mapping of interface to the concrete class we expect the factory to create
        Object[][] expectations = new Object[][]{
                {Deque.class,        ArrayDeque.class},
                {Queue.class,        LinkedList.class},
                {List.class,         ArrayList.class},
                {NavigableSet.class, TreeSet.class},
                {SortedSet.class,    TreeSet.class},
                {Set.class,          LinkedHashSet.class},
                {Collection.class,   ArrayList.class}
        };

        for (Object[] pair : expectations) {
            @SuppressWarnings("unchecked")
            Class<?> iface = (Class<?>) pair[0];
            Class<?> expectedImpl = (Class<?>) pair[1];

            Object result = factory.newInstance(iface, dummy, resolver);
            assertNotNull("Factory returned null for " + iface.getName(), result);
            assertThat("Factory returned wrong type for " + iface.getName(),
                    result, Matchers.instanceOf(expectedImpl));
        }

        // Verify that an unsupported class triggers the expected exception
        try {
            factory.newInstance(String.class, dummy, resolver);
            fail("Expected JsonIoException for unsupported class");
        } catch (JsonIoException e) {
            assertThat(e.getMessage(),
                    Matchers.containsString("CollectionFactory handed Class for which it was not expecting"));
        }
    }
}
