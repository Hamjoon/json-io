package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import java.util.Map;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class MapResolver_traverseCollection_3_SBTest {

    /**
     * Subclass that makes the protected {@code traverseCollection} method visible for testing.
     */
    private static class TestMapResolver extends MapResolver {
        TestMapResolver(ReadOptions options, ReferenceTracker tracker, Converter converter) {
            super(options, tracker, converter);
        }

        // expose the method we want to test
        void callTraverseCollection(JsonObject jsonObj) {
            super.traverseCollection(jsonObj);
        }
    }

    @Test
    public void testTraverseCollection() throws Exception {
        // --------------------------------------------------------------------
        // Arrange – create the objects that will be placed inside the collection
        // --------------------------------------------------------------------
        // 1) A JsonObject that is *convertible* (no reference id)
        JsonObject convertible = new JsonObject();
        convertible.setJavaType(String.class);          // type we will claim is convertible
        convertible.setReferenceId(null);               // no reference

        // 2) A JsonObject that is a *reference* to another JsonObject
        JsonObject referenced = new JsonObject();
        referenced.setJavaType(Integer.class);         // type we will claim is convertible
        referenced.setTarget(123);                     // original target (will be replaced)

        JsonObject referenceHolder = new JsonObject();
        referenceHolder.setReferenceId(42L);           // points to the above object

        // 3) An array element inside the collection (should trigger a push)
        Object[] innerArray = new Object[] { "x", "y" };

        // Build the outer collection JsonObject
        JsonObject collection = new JsonObject();
        collection.setJsonArray(new Object[] { convertible, referenceHolder, innerArray });

        // --------------------------------------------------------------------
        // Mock the Converter and configure its behaviour
        // --------------------------------------------------------------------
        Converter mockConverter = Mockito.mock(Converter.class);
        // convertible element
        Mockito.when(mockConverter.isConversionSupportedFor(Map.class, String.class))
               .thenReturn(true);
        Mockito.when(mockConverter.convert(convertible, String.class))
               .thenReturn("convertedString");
        // referenced element
        Mockito.when(mockConverter.isConversionSupportedFor(Map.class, Integer.class))
               .thenReturn(true);
        Mockito.when(mockConverter.convert(referenced, Integer.class))
               .thenReturn(456);

        // --------------------------------------------------------------------
        // Prepare the MapResolver under test (spy so we can verify push)
        // --------------------------------------------------------------------
        ReadOptions dummyOptions = Mockito.mock(ReadOptions.class);
        // ReferenceTracker in the current library is a simple Map‑like holder
        ReferenceTracker references = new ReferenceTracker();
        references.put(42L, referenced);   // store the referenced object

        TestMapResolver resolver = Mockito.spy(
                new TestMapResolver(dummyOptions, references, mockConverter));

        // --------------------------------------------------------------------
        // Act – invoke the method under test
        // --------------------------------------------------------------------
        resolver.callTraverseCollection(collection);

        // --------------------------------------------------------------------
        // Assert – verify the collection array has been transformed correctly
        // --------------------------------------------------------------------
        Object[] resultArray = collection.getJsonArray();
        assertThat(resultArray, arrayWithSize(3));

        // first element should have been converted
        assertEquals("convertedString", resultArray[0]);

        // second element should now be the *target* of the referenced JsonObject (converted)
        assertEquals(456, resultArray[1]);

        // third element should still be the original array (push does not modify the array entry)
        assertSame(innerArray, resultArray[2]);

        // --------------------------------------------------------------------
        // Verify that push was called exactly once for the inner array element
        // --------------------------------------------------------------------
        ArgumentCaptor<JsonObject> pushCaptor = ArgumentCaptor.forClass(JsonObject.class);
        Mockito.verify(resolver, Mockito.times(1)).push(pushCaptor.capture());

        JsonObject pushed = pushCaptor.getValue();
        assertNotNull(pushed);
        // the pushed JsonObject must contain the inner array we supplied
        assertArrayEquals(innerArray, pushed.getJsonArray());

        // --------------------------------------------------------------------
        // Verify that the convertible JsonObject was marked as finished
        // --------------------------------------------------------------------
        assertTrue(convertible.isFinished());

        // Verify that the referenced JsonObject was marked as finished target
        assertTrue(referenced.isFinishedTarget());
        // its target should now be the converted value (456)
        assertEquals(456, referenced.getTarget());
    }
}
