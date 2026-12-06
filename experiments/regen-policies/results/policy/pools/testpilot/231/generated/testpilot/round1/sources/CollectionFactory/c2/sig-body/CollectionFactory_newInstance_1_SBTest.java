package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonIoException;
import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.*;

public class CollectionFactory_newInstance_1_SBTest {

    @Test
    public void testNewInstance() {
        CollectionFactory factory = new CollectionFactory();

        // Verify that each supported collection interface yields the expected concrete implementation
        Object[][] cases = {
                {Deque.class, ArrayDeque.class},
                {Queue.class, LinkedList.class},
                {List.class, ArrayList.class},
                {NavigableSet.class, TreeSet.class},
                {SortedSet.class, TreeSet.class},
                {Set.class, LinkedHashSet.class},
                {Collection.class, ArrayList.class}
        };

        for (Object[] pair : cases) {
            Class<?> iface = (Class<?>) pair[0];
            Class<?> expected = (Class<?>) pair[1];
            Object result = factory.newInstance(iface, null, null);
            assertThat("Factory should return a " + expected.getSimpleName() + " for " + iface.getSimpleName(),
                    result, Matchers.instanceOf(expected));
        }

        // Verify that an unsupported class triggers a JsonIoException
        try {
            factory.newInstance(String.class, null, null);
            fail("Expected JsonIoException for unsupported class");
        } catch (JsonIoException e) {
            assertThat(e.getMessage(), Matchers.containsString("CollectionFactory handed Class"));
        }
    }
}
