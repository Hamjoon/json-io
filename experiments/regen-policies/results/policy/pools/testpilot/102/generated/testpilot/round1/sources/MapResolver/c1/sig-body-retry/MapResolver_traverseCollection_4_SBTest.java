package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;

/**
 * Tests the protected {@code MapResolver.traverseCollection(JsonObject)} method.
 * The test uses a concrete subclass that exposes the method publicly and
 * stubs out all external interactions (creation, reference handling, etc.).
 */
public class MapResolver_traverseCollection_4_SBTest {

    /**
     * Concrete subclass that makes {@code traverseCollection} public and
     * provides minimal implementations for the abstract/protected collaborators.
     */
    private static class TestMapResolver extends MapResolver {
        private final ReadOptions readOptions;
        private final References references;

        public TestMapResolver() {
            // create the required collaborators for the super‑constructor
            ReadOptions ro = Mockito.mock(ReadOptions.class);
            // the test never cares about reference‑ability, always return false
            Mockito.when(ro.isNonReferenceableClass(Mockito.any())).thenReturn(false);
            this.readOptions = ro;

            this.references = Mockito.mock(References.class);

            // ReferenceTracker and Converter are not used in this test – mock them
            ReferenceTracker rt = Mockito.mock(ReferenceTracker.class);
            Converter conv = Mockito.mock(Converter.class);

            super(readOptions, rt, conv);
        }

        // expose the protected method
        public void publicTraverse(JsonObject jsonObj) {
            super.traverseCollection(jsonObj);
        }

        // create a simple ArrayList as the collection instance
        @Override
        protected Object createInstance(JsonObject jObj) {
            List<Object> list = new ArrayList<>();
            jObj.setTarget(list);
            return list;
        }

        // no‑op for push – not needed for this test
        @Override
        public void push(JsonObject jObj) {
            // nothing
        }

        // stubbed References – never used in this test
        @Override
        public References getReferences() {
            return references;
        }

        // stubbed ReadOptions – always reports classes as referenceable
        @Override
        public ReadOptions getReadOptions() {
            return readOptions;
        }
    }

    @Test
    public void testTraverseCollection() {
        // --- arrange ---------------------------------------------------------
        // mock JsonObject – only the methods used in the exercised code path are stubbed
        JsonObject jsonObj = Mockito.mock(JsonObject.class);

        // the collection is initially null, forcing createInstance to be invoked
        Mockito.when(jsonObj.isFinished()).thenReturn(false);
        Mockito.when(jsonObj.getTarget()).thenReturn(null);
        Object[] items = new Object[] { "first", "second", "third" };
        Mockito.when(jsonObj.getItems()).thenReturn(items);

        // capture the collection that createInstance assigns via setTarget()
        final Collection<?>[] capturedCollection = new Collection<?>[1];
        Mockito.doAnswer(invocation -> {
            Object target = invocation.getArgument(0);
            capturedCollection[0] = (Collection<?>) target;
            return null;
        }).when(jsonObj).setTarget(any());

        // --- act -------------------------------------------------------------
        TestMapResolver resolver = new TestMapResolver();
        resolver.publicTraverse(jsonObj);

        // --- assert ----------------------------------------------------------
        // verify that setFinished() was called
        Mockito.verify(jsonObj).setFinished();

        // the collection should have been created and populated with the three strings
        assertNotNull("Collection should have been created", capturedCollection[0]);
        assertEquals("Collection should contain three elements", 3, capturedCollection[0].size());
        assertTrue("First element should be 'first'", capturedCollection[0].contains("first"));
        assertTrue("Second element should be 'second'", capturedCollection[0].contains("second"));
        assertTrue("Third element should be 'third'", capturedCollection[0].contains("third"));
    }
}
