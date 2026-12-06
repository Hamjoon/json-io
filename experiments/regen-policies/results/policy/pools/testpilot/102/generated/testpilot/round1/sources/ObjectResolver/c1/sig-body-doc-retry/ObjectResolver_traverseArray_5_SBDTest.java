package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

public class ObjectResolver_traverseArray_5_SBDTest {

    /**
     * Minimal concrete subclass of {@link ObjectResolver} that exposes the
     * protected {@code traverseArray} method for testing and supplies stubbed
     * dependencies.
     */
    private static class TestResolver extends ObjectResolver {
        private final ReadOptions readOptions;
        private final ReferenceTracker referenceTracker;
        private final Converter converter;

        TestResolver(ReadOptions ro, ReferenceTracker rt, Converter cv) {
            // ObjectResolver does not have a no‑arg constructor; we must forward
            // the three required arguments to the super‑constructor.
            super(ro, rt, cv);
            this.readOptions = ro;
            this.referenceTracker = rt;
            this.converter = cv;
        }

        @Override
        public ReadOptions getReadOptions() {
            return readOptions;
        }

        @Override
        public ReferenceTracker getReferences() {
            return referenceTracker;
        }

        // expose the protected method for the test
        public void callTraverse(JsonObject jsonObj) {
            super.traverseArray(jsonObj);
        }
    }

    @Test
    public void testTraverseArray() {
        // --- arrange ---------------------------------------------------------
        // target array that will be filled by traverseArray
        int[] targetArray = new int[3];

        // mock JsonObject to supply the required behaviour
        JsonObject jsonObj = mock(JsonObject.class);
        when(jsonObj.isFinished()).thenReturn(false);
        when(jsonObj.size()).thenReturn(3);
        when(jsonObj.getTarget()).thenReturn(targetArray);
        when(jsonObj.getItems()).thenReturn(new Object[]{1, 2, 3});
        when(jsonObj.getType()).thenReturn(int[].class);
        // setFinished() and clear() are void – just verify they are called
        doNothing().when(jsonObj).setFinished();
        doNothing().when(jsonObj).clear();

        // stubbed dependencies – they are not used for this simple case
        ReadOptions readOptions = mock(ReadOptions.class);
        when(readOptions.isNonReferenceableClass(any(Class.class))).thenReturn(false);
        ReferenceTracker referenceTracker = mock(ReferenceTracker.class);
        Converter converter = mock(Converter.class);   // required by ObjectResolver ctor

        // resolver under test
        TestResolver resolver = new TestResolver(readOptions, referenceTracker, converter);

        // --- act -------------------------------------------------------------
        resolver.callTraverse(jsonObj);

        // --- assert ----------------------------------------------------------
        // verify that the array was populated with the expected values
        assertArrayEquals(new int[]{1, 2, 3}, targetArray);

        // verify that JsonObject lifecycle methods were invoked
        verify(jsonObj, times(1)).setFinished();
        verify(jsonObj, times(1)).clear();
    }
}
