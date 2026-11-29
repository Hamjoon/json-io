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

        // The method does not use JsonObject or Resolver, so we can pass null.
        JsonObject dummyObj = null;
        Resolver dummyResolver = null;

        // Mapping of interface to the concrete class we expect.
        Map<Class<?>, Class<?>> expectations = new LinkedHashMap<>();
        expectations.put(Deque.class, ArrayDeque.class);
        expectations.put(Queue.class, LinkedList.class);
        expectations.put(List.class, ArrayList.class);
        expectations.put(NavigableSet.class, TreeSet.class);
        expectations.put(SortedSet.class, TreeSet.class);
        expectations.put(Set.class, LinkedHashSet.class);
        expectations.put(Collection.class, ArrayList.class);

        // Verify each interface returns an instance of the expected concrete class.
        for (Map.Entry<Class<?>, Class<?>> entry : expectations.entrySet()) {
            Class<?> iface = entry.getKey();
            Class<?> expectedImpl = entry.getValue();

            Object instance = factory.newInstance(iface, dummyObj, dummyResolver);
            assertNotNull("Factory returned null for " + iface.getName(), instance);
            assertThat("Factory returned wrong type for " + iface.getName(),
                    instance, Matchers.instanceOf(expectedImpl));
        }

        // Verify that an unsupported class results in JsonIoException.
        try {
            factory.newInstance(String.class, dummyObj, dummyResolver);
            fail("Expected JsonIoException for unsupported class String");
        } catch (JsonIoException e) {
            assertTrue(e.getMessage().contains("CollectionFactory handed Class for which it was not expecting"));
        }
    }
}
