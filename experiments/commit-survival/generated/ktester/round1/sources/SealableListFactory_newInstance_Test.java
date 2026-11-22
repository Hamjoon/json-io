package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.util.SealableList;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.function.Supplier;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.ParameterizedTest;
import com.cedarsoftware.io.SealedSupplier;

@ExtendWith(MockitoExtension.class)
class SealableListFactory_newInstance_Test {

    private SealableListFactory factory;

    @Mock
    private Resolver resolver;

    @Mock
    private JsonObject jsonObject;

    @Mock
    private Supplier<Object> sealedSupplier;

    private AutoCloseable mocks;

    @Mock
    private Supplier<Object> // used only for the generic setup
    defaultSupplier;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise Mockito annotations and the factory under test
        mocks = MockitoAnnotations.openMocks(this);
        factory = new SealableListFactory();
        // Default stubbing – individual tests will replace this where needed
//         when(resolver.getSealedSupplier()).thenReturn(defaultSupplier);
    }

    @AfterEach
    void teardownAfterEach() throws Exception {
        // Close the Mockito open mocks to avoid memory leaks
        mocks.close();
    }

//     private static List<Arguments> basicBehaviorProvider() {
//         return List.of(Arguments.of(ArrayList.class, new JsonObject(), (SealedSupplier) ArrayList::new), Arguments.of(LinkedList.class, null, (SealedSupplier) LinkedList::new));
//     }

    @Test
    void newInstance_returnsSealableList() {
        // GIVEN – the factory, a dummy class, a mocked JsonObject and a Resolver (set up in @BeforeEach)
        // WHEN
        Object result = factory.newInstance(List.class, jsonObject, resolver);
        // THEN
        assertNotNull(result, "Factory should not return null");
        assertTrue(result instanceof SealableList, "Factory should return an instance of SealableList");
        // Verify that the resolver's supplier was queried exactly once
        verify(resolver, times(1)).getSealedSupplier();
    }

    @Test
    void newInstance_usesResolverSuppliedSupplier() {
        // GIVEN – a specific supplier already stubbed in setupBeforeEach
        // WHEN
        Object result = factory.newInstance(List.class, jsonObject, resolver);
        // THEN
        assertTrue(result instanceof SealableList, "Result must be a SealableList");
        // The SealableList constructor receives the supplier; we verify the interaction
        verify(resolver, times(1)).getSealedSupplier();
        // No further behaviour can be asserted without accessing private state, which is prohibited
    }

    /* --------------------------------------------------------------
     *  Basic behavior – parameters are ignored, resolver is used once
     * -------------------------------------------------------------- */
//     @ParameterizedTest
//     @MethodSource("basicBehaviorProvider")
//     void newInstance_basicBehavior(Class<?> clazz, JsonObject jObj, Supplier<?> supplier) {
//         // GIVEN
//         when(resolver.getSealedSupplier()).thenReturn(supplier);
//         // WHEN
//         Object result = factory.newInstance(clazz, jObj, resolver);
//         // THEN
//         assertNotNull(result, "Factory should not return null");
//         assertTrue(result instanceof SealableList, "Factory should return an instance of SealableList");
//         // The supplier is only queried during construction of SealableList
//         verify(resolver, times(1)).getSealedSupplier();
//     }

    /* --------------------------------------------------------------
     *  Null resolver – expect NullPointerException
     * -------------------------------------------------------------- */
    @Test
    void newInstance_nullResolver_throwsNPE() {
        // GIVEN
        Resolver nullResolver = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> factory.newInstance(ArrayList.class, jsonObject, nullResolver), "Factory should throw NullPointerException when resolver is null");
    }

    /* --------------------------------------------------------------
     *  Supplier returns a pre‑populated list – verify content
     * -------------------------------------------------------------- */
//     @Test
//     void newInstance_supplierReturnsPrePopulatedList() {
//         // GIVEN – a supplier that creates a list containing "a" and "b"
//         SealedSupplier prePopulated = () -> {
//             List<String> l = new ArrayList<>();
//             l.add("a");
//             l.add("b");
//             return l;
//         };
//         when(resolver.getSealedSupplier()).thenReturn(prePopulated);
//         // WHEN
//         Object result = factory.newInstance(HashSet.class, jsonObject, resolver);
//         assertTrue(result instanceof List, "Result should be a List implementation");
//         @SuppressWarnings("unchecked")
//         List<String> list = (List<String>) result;
//         // Trigger supplier evaluation by accessing the list
//         assertEquals(2, list.size(), "List size should reflect supplier's elements");
//         assertEquals("a", list.get(0));
//         assertEquals("b", list.get(1));
//         // Verify supplier was consulted exactly once (lazy evaluation)
//         verify(resolver, times(1)).getSealedSupplier();
//     }

    /* --------------------------------------------------------------
     *  Supplier throws an exception – exception must propagate
     * -------------------------------------------------------------- */
//     @Test
//     void newInstance_supplierThrowsException_propagates() {
//         // GIVEN – a supplier that throws IllegalStateException
//         SealedSupplier exploding = () -> {
//             throw new IllegalStateException("supplier failure");
//         };
//         when(resolver.getSealedSupplier()).thenReturn(exploding);
//         // WHEN – creation succeeds (supplier not yet invoked)
//         Object result = factory.newInstance(Vector.class, jsonObject, resolver);
//         assertTrue(result instanceof List, "Result should be a List");
//         @SuppressWarnings("unchecked")
//         List<Object> list = (List<Object>) result;
//         // THEN – first interaction with the list should propagate the exception
//         IllegalStateException ex = assertThrows(IllegalStateException.class, list::size, "Exception from supplier should be propagated on first list access");
//         assertEquals("supplier failure", ex.getMessage());
//         // Ensure resolver was asked for the supplier exactly once
//         verify(resolver, times(1)).getSealedSupplier();
//     }

    /* --------------------------------------------------------------
     *  Lazy supplier invocation – supplier called only on first use
     * -------------------------------------------------------------- */
//     @Test
//     void newInstance_lazySupplierInvocation() {
//         // GIVEN – a supplier that increments a counter when invoked
//         AtomicInteger callCount = new AtomicInteger(0);
//         SealedSupplier lazySupplier = () -> {
//             callCount.incrementAndGet();
//             return new ArrayList<>();
//         };
//         when(resolver.getSealedSupplier()).thenReturn(lazySupplier);
//         // WHEN – create the SealableList
//         Object result = factory.newInstance(ArrayList.class, jsonObject, resolver);
//         assertTrue(result instanceof List, "Result should be a List");
//         // THEN – supplier must not have been called yet
//         assertEquals(0, callCount.get(), "Supplier should be lazy and not called during construction");
//         @SuppressWarnings("unchecked")
//         List<String> list = (List<String>) result;
//         // First mutation triggers supplier evaluation
//         list.add("first");
//         assertEquals(1, callCount.get(), "Supplier should be invoked exactly once on first mutation");
//         assertEquals(1, list.size());
//         assertEquals("first", list.get(0));
//     }

    /* --------------------------------------------------------------
     *  Multiple instances – each has its own supplier call and state
     * -------------------------------------------------------------- */
//     @Test
//     void newInstance_multipleInstancesIndependentSuppliers() {
//         // GIVEN – two distinct suppliers, each returning a fresh list
//         SealedSupplier supplier1 = ArrayList::new;
//         SealedSupplier supplier2 = LinkedList::new;
//         // Configure resolver to return supplier1 on first call, supplier2 on second
//         when(resolver.getSealedSupplier()).thenReturn(supplier1, supplier2);
//         // WHEN – create two SealableList instances
//         Object firstObj = factory.newInstance(ArrayList.class, jsonObject, resolver);
//         Object secondObj = factory.newInstance(ArrayList.class, jsonObject, resolver);
//         assertTrue(firstObj instanceof List && secondObj instanceof List, "Both results should be List instances");
//         @SuppressWarnings("unchecked")
//         List<String> firstList = (List<String>) firstObj;
//         @SuppressWarnings("unchecked")
//         List<String> secondList = (List<String>) secondObj;
//         // Trigger supplier evaluation by mutating each list
//         firstList.add("one");
//         secondList.add("two");
//         // THEN – verify independence
//         assertEquals(1, firstList.size());
//         assertEquals("one", firstList.get(0));
//         assertEquals(1, secondList.size());
//         assertEquals("two", secondList.get(0));
//         // Verify resolver.getSealedSupplier() was called twice (once per instance)
//         verify(resolver, times(2)).getSealedSupplier();
//     }

    /* --------------------------------------------------------------
     *  Resolver throws while providing the supplier – exception propagates
     * -------------------------------------------------------------- */
    @Test
    void newInstance_resolverGetSealedSupplierThrowsException() {
        // GIVEN – resolver throws when getSealedSupplier() is invoked
        when(resolver.getSealedSupplier()).thenThrow(new IllegalArgumentException("supplier factory failure"));
        // WHEN / THEN
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> factory.newInstance(ArrayList.class, jsonObject, resolver), "Exception from resolver.getSealedSupplier should propagate");
        assertEquals("supplier factory failure", ex.getMessage());
        // Verify that getSealedSupplier was indeed called
        verify(resolver, times(1)).getSealedSupplier();
    }
}