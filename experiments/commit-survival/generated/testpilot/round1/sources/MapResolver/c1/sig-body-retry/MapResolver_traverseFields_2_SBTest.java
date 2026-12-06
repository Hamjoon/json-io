package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import java.util.*;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;

public class MapResolver_traverseFields_2_SBTest {

    @Test
    public void testTraverseFields() {
        /* -------------------------------------------------
         *  Set‑up a dummy target object and its injector map
         * ------------------------------------------------- */
        class DummyTarget { /* empty – only used for its class */ }
        DummyTarget target = new DummyTarget();

        // injectors for two fields we want to test conversion logic
        Injector intInjector = mock(Injector.class);
        // need a raw cast because Mockito cannot infer the generic type for primitive Class
        when(intInjector.getType()).thenReturn((Class) int.class);
        Injector integerInjector = mock(Injector.class);
        when(integerInjector.getType()).thenReturn((Class) Integer.class);

        Map<String, Injector> injectorMap = new HashMap<>();
        injectorMap.put("primitiveField", intInjector);
        injectorMap.put("stringTrimField", integerInjector);

        // mock ReadOptions to return the injector map for DummyTarget
        ReadOptions readOptions = mock(ReadOptions.class);
        when(readOptions.getDeepInjectorMap(DummyTarget.class)).thenReturn(injectorMap);
        // make isNonReferenceableClass return false for all (not used in this test)
        when(readOptions.isNonReferenceableClass(any())).thenReturn(false);

        // mock Converter – simple conversion for primitives, otherwise identity
        Converter converter = mock(Converter.class);
        when(converter.convert(any(), eq(int.class))).thenAnswer(inv -> {
            Object src = inv.getArgument(0);
            return Integer.parseInt(src.toString());
        });
        when(converter.convert(any(), eq(Integer.class))).thenAnswer(inv -> {
            Object src = inv.getArgument(0);
            return Integer.valueOf(src.toString());
        });
        // identity for everything else
        when(converter.convert(any(), any())).thenAnswer(inv -> inv.getArgument(0));

        // mock references map – contains a single reference id -> JsonObject
        JsonObject referencedObject = new JsonObject();
        referencedObject.put("refKey", "refValue");
        Map<Long, JsonObject> references = new HashMap<>();
        references.put(1L, referencedObject);

        // mock ReferenceTracker to return the above map
        ReferenceTracker referenceTracker = mock(ReferenceTracker.class);
        when(referenceTracker.getReferences()).thenReturn(references);

        /* -------------------------------------------------
         *  Create the JsonObject that will be traversed
         * ------------------------------------------------- */
        JsonObject jsonObj = new JsonObject();
        jsonObj.setTarget(target);

        // 1. null value
        jsonObj.put("nullField", null);

        // 2. array value
        String[] array = new String[]{"a", "b"};
        jsonObj.put("arrayField", array);

        // 3. JsonObject with a reference id
        JsonObject withRef = mock(JsonObject.class);
        when(withRef.getReferenceId()).thenReturn(1L);
        jsonObj.put("jsonObjField", withRef);

        // 4. JsonObject without a reference id (should be pushed)
        JsonObject withoutRef = mock(JsonObject.class);
        when(withoutRef.getReferenceId()).thenReturn(null);
        jsonObj.put("jsonObjNoRef", withoutRef);

        // 5. primitive conversion – string that should become int
        jsonObj.put("primitiveField", "123");

        // 6. empty‑string conversion – should become null for non‑String field
        jsonObj.put("stringTrimField", "   ");

        /* -------------------------------------------------
         *  Spy on MapResolver to intercept push() calls
         * ------------------------------------------------- */
        MapResolver resolver = spy(new MapResolver(readOptions, referenceTracker, converter));

        // capture arguments passed to push()
        ArgumentCaptor<JsonObject> pushCaptor = ArgumentCaptor.forClass(JsonObject.class);
        doNothing().when(resolver).push(pushCaptor.capture());

        /* -------------------------------------------------
         *  Execute the method under test
         * ------------------------------------------------- */
        resolver.traverseFields(jsonObj);

        /* -------------------------------------------------
         *  Verify the resulting JsonObject contents
         * ------------------------------------------------- */
        // null field stays null
        assertTrue(jsonObj.containsKey("nullField"));
        assertNull(jsonObj.get("nullField"));

        // array field stays the same array instance
        assertSame(array, jsonObj.get("arrayField"));

        // jsonObjField should be replaced by the referenced object
        assertSame(referencedObject, jsonObj.get("jsonObjField"));

        // jsonObjNoRef should still be the original mock (push was called)
        assertSame(withoutRef, jsonObj.get("jsonObjNoRef"));

        // primitiveField should be converted to Integer 123
        assertEquals(123, jsonObj.get("primitiveField"));

        // stringTrimField should become null because of empty/blank string
        assertNull(jsonObj.get("stringTrimField"));

        // target must be cleared after traversal
        assertNull(jsonObj.getTarget());

        /* -------------------------------------------------
         *  Verify that push() was called for the array wrapper
         *  and for the JsonObject without a reference id
         * ------------------------------------------------- */
        List<JsonObject> pushed = pushCaptor.getAllValues();
        // we expect exactly two pushes: one for the array wrapper, one for withoutRef
        assertThat(pushed, hasSize(2));

        // first push should be the array wrapper (its internal jsonArray is set)
        JsonObject arrayWrapper = pushed.get(0);
        assertNotNull(arrayWrapper);
        // the wrapper holds the original array via setJsonArray – we just ensure it's a different object
        assertNotSame(jsonObj, arrayWrapper);

        // second push should be the JsonObject without a reference id
        assertSame(withoutRef, pushed.get(1));
    }
}
