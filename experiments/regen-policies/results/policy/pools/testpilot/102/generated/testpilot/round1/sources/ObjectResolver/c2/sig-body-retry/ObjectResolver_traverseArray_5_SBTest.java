package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import static org.mockito.Mockito.*;

public class ObjectResolver_traverseArray_5_SBTest {

    /**
     * Test that {@code ObjectResolver.traverseArray(JsonObject)} correctly resolves a
     * JsonObject element that contains a reference id. The reference is looked up via the
     * {@code ReferenceTracker} and the target of that reference is placed into the
     * underlying Java array.
     */
    @Test
    public void testTraverseArray() throws Exception {
        // ----- Arrange ---------------------------------------------------------

        // Mock the ReadOptions – not used in this particular scenario.
        ReadOptions mockReadOptions = mock(ReadOptions.class);

        // Mock the ReferenceTracker to return a JsonObject whose target is the Integer 99.
        ReferenceTracker mockRefTracker = mock(ReferenceTracker.class);
        JsonObject referencedJson = new JsonObject();
        referencedJson.setTarget(Integer.valueOf(99));
        when(mockRefTracker.getOrThrow(eq(Long.valueOf(1L)))).thenReturn(referencedJson);

        // Mock a Converter – not used for this test but required by the constructor.
        Converter mockConverter = mock(Converter.class);

        // Create the JsonObject that will be the array element containing the reference id.
        JsonObject refHolder = new JsonObject();
        refHolder.setReferenceId(Long.valueOf(1L));   // this signals a reference

        // Create the main JsonObject that represents the array we are traversing.
        Integer[] targetArray = new Integer[2];
        JsonObject arrayJson = new JsonObject();
        arrayJson.setTarget(targetArray);                     // the actual Java array
        arrayJson.setType(Integer[].class);                  // the declared type
        arrayJson.setItems(new Object[]{null, refHolder});   // first element null, second a reference

        // ----- Create a concrete resolver that uses the mocks ------------------

        class TestResolver extends ObjectResolver {
            TestResolver(ReadOptions ro, ReferenceTracker rt, Converter conv) {
                super(ro, rt, conv);
            }

            // Expose the protected method for testing
            public void callTraverseArray(JsonObject json) {
                super.traverseArray(json);
            }
        }

        TestResolver resolver = new TestResolver(mockReadOptions, mockRefTracker, mockConverter);

        // ----- Act --------------------------------------------------------------

        resolver.callTraverseArray(arrayJson);

        // ----- Assert -----------------------------------------------------------

        // The underlying Java array should now contain the resolved reference.
        assertNull("First element should remain null", targetArray[0]);
        assertEquals("Second element should be the resolved Integer 99",
                     Integer.valueOf(99), targetArray[1]);

        // Verify that the reference tracker was consulted exactly once with id 1L.
        verify(mockRefTracker, times(1)).getOrThrow(eq(Long.valueOf(1L)));
    }
}
