package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonIoException;
import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class CollectionFactoryTest {

    /** Simple concrete Resolver implementation – the factory does not use any of its behaviour. */
    private static class DummyResolver extends Resolver {
        DummyResolver() {
            super(null, null, null);
        }

        @Override public void traverseFields(JsonObject jsonObj) { }
        @Override protected Object readWithFactoryIfExists(Object o, java.lang.reflect.Type compType) { return null; }
        @Override protected void traverseCollection(JsonObject jsonObj) { }
        @Override protected void traverseArray(JsonObject jsonObj) { }
        @Override protected void traverseMap(JsonObject jsonObj) { }
        @Override protected Object resolveArray(java.lang.reflect.Type suggestedType, List<Object> list) { return null; }
    }

    private final CollectionFactory factory = new CollectionFactory();
    private final JsonObject dummyJson = new JsonObject();   // content never inspected by the factory
    private final Resolver dummyResolver = new DummyResolver();

    /* -------------------------------------------------------------
     *  Positive tests – each supported super‑type returns the expected concrete collection.
     *  ------------------------------------------------------------- */

    @Test
    public void newInstance_WithDeque_ReturnsArrayDeque() {
        Object result = factory.newInstance(Deque.class, dummyJson, dummyResolver);
        assertThat(result, instanceOf(ArrayDeque.class));
        assertTrue(result instanceof Deque);
    }

    @Test
    public void newInstance_WithQueue_ReturnsLinkedList() {
        Object result = factory.newInstance(Queue.class, dummyJson, dummyResolver);
        assertThat(result, instanceOf(LinkedList.class));
        assertTrue(result instanceof Queue);
    }

    @Test
    public void newInstance_WithList_ReturnsArrayList() {
        Object result = factory.newInstance(List.class, dummyJson, dummyResolver);
        assertThat(result, instanceOf(ArrayList.class));
        assertTrue(result instanceof List);
    }

    @Test
    public void newInstance_WithNavigableSet_ReturnsTreeSet() {
        Object result = factory.newInstance(NavigableSet.class, dummyJson, dummyResolver);
        assertThat(result, instanceOf(TreeSet.class));
        assertTrue(result instanceof NavigableSet);
    }

    @Test
    public void newInstance_WithSortedSet_ReturnsTreeSet() {
        Object result = factory.newInstance(SortedSet.class, dummyJson, dummyResolver);
        assertThat(result, instanceOf(TreeSet.class));
        assertTrue(result instanceof SortedSet);
    }

    @Test
    public void newInstance_WithSet_ReturnsLinkedHashSet() {
        Object result = factory.newInstance(Set.class, dummyJson, dummyResolver);
        assertThat(result, instanceOf(LinkedHashSet.class));
        assertTrue(result instanceof Set);
    }

    @Test
    public void newInstance_WithCollection_ReturnsArrayList() {
        Object result = factory.newInstance(Collection.class, dummyJson, dummyResolver);
        assertThat(result, instanceOf(ArrayList.class));
        assertTrue(result instanceof Collection);
    }

    /* -------------------------------------------------------------
     *  Edge‑case tests – concrete classes that implement the supported interfaces.
     *  ------------------------------------------------------------- */

    @Test
    public void newInstance_WithConcreteArrayDeque_AsDeque_ReturnsArrayDeque() {
        Object result = factory.newInstance(ArrayDeque.class, dummyJson, dummyResolver);
        assertThat(result, instanceOf(ArrayDeque.class));
    }

    @Test
    public void newInstance_WithConcreteLinkedList_AsQueue_ReturnsLinkedList() {
        Object result = factory.newInstance(LinkedList.class, dummyJson, dummyResolver);
        assertThat(result, instanceOf(LinkedList.class));
    }

    @Test
    public void newInstance_WithConcreteTreeSet_AsSortedSet_ReturnsTreeSet() {
        Object result = factory.newInstance(TreeSet.class, dummyJson, dummyResolver);
        assertThat(result, instanceOf(TreeSet.class));
    }

    /* -------------------------------------------------------------
     *  Negative test – class not recognised should throw JsonIoException.
     *  ------------------------------------------------------------- */

    @Test(expected = JsonIoException.class)
    public void newInstance_WithUnsupportedClass_ThrowsException() {
        factory.newInstance(String.class, dummyJson, dummyResolver);
    }

    /* -------------------------------------------------------------
     *  Additional verification – the exception message contains the class name.
     *  ------------------------------------------------------------- */

    @Test
    public void newInstance_ExceptionMessageContainsClassName() {
        try {
            factory.newInstance(String.class, dummyJson, dummyResolver);
            fail("Expected JsonIoException to be thrown");
        } catch (JsonIoException ex) {
            assertThat(ex.getMessage(), containsString(String.class.getName()));
        }
    }
}
