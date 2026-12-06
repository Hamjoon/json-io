package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.*;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class MapResolver_traverseFields_2_SBTest {

    @Test
    public void testTraverseFields() {
        // ----- Mocks & test data -------------------------------------------------
        // Target object – just a dummy instance whose class will be used for injector lookup
        Object target = new Object();

        // Injector for field "intField" that expects an Integer
        @SuppressWarnings("unchecked")
        Injector<Integer> intInjector = Mockito.mock(Injector.class);
        // getType() is generic, so we need a cast to satisfy the generic return type
        Mockito.<Class<?>>when(intInjector.getType()).thenReturn(Integer.class);

        // ReadOptions mock – supplies injector map and non‑referenceable info
        ReadOptions readOptions = Mockito.mock(ReadOptions.class);
        Map<String, Injector> injectorMap = new HashMap<>();
        injectorMap.put("intField", intInjector);
        Mockito.when(readOptions.getDeepInjectorMap(target.getClass())).thenReturn(injectorMap);
        Mockito.when(readOptions.isNonReferenceableClass(Integer.class)).thenReturn(false);

        // Converter mock – handles conversion from String to Integer
        Converter converter = Mockito.mock(Converter.class);
        Mockito.when(converter.isConversionSupportedFor(String.class, Integer.class)).thenReturn(true);
        Mockito.when(converter.convert("123", Integer.class)).thenReturn(123);

        // ReferenceTracker mock – resolves reference id 5 to a JsonObject
        ReferenceTracker refTracker = Mockito.mock(ReferenceTracker.class);
        JsonObject referencedObject = new JsonObject();
        referencedObject.put("refKey", "refValue");
        Mockito.when(refTracker.getOrThrow(5L)).thenReturn(referencedObject);

        // ----- JsonObject under test ---------------------------------------------
        JsonObject jsonObj = new JsonObject();
        jsonObj.setTarget(target);

        // 1. Field that will be converted via injector
        jsonObj.put("intField", "123");

        // 2. Null value field
        jsonObj.put("nullField", null);

        // 3. Array field
        int[] array = new int[]{1, 2, 3};
        jsonObj.put("arrayField", array);

        // 4. JsonObject with a reference id
        JsonObject refJson = new JsonObject();
        refJson.setReferenceId(5L);
        jsonObj.put("refField", refJson);

        // 5. Nested JsonObject without a reference id (should be pushed)
        JsonObject nestedJson = new JsonObject();
        nestedJson.put("inner", "value");
        jsonObj.put("nestedField", nestedJson);

        // ----- MapResolver subclass that uses the mocks ---------------------------
        class TestMapResolver extends MapResolver {
            final List<JsonObject> pushed = new ArrayList<>();

            TestMapResolver(ReadOptions ro, ReferenceTracker rt, Converter cv) {
                super(ro, rt, cv);
            }

            @Override
            protected void push(JsonObject obj) {
                pushed.add(obj);
            }
        }

        TestMapResolver resolver = new TestMapResolver(readOptions, refTracker, converter);

        // ----- Execute method under test -----------------------------------------
        resolver.traverseFields(jsonObj);

        // ----- Verify transformations --------------------------------------------
        // intField should be converted to Integer 123
        assertThat(jsonObj.get("intField"), is(123));

        // nullField should remain null
        assertThat(jsonObj.get("nullField"), nullValue());

        // arrayField should be the same array instance
        assertThat(jsonObj.get("arrayField"), sameInstance(array));

        // refField should be replaced with the referenced JsonObject
        assertThat(jsonObj.get("refField"), sameInstance(referencedObject));

        // nestedField should still be the original JsonObject and should have been pushed
        assertThat(jsonObj.get("nestedField"), sameInstance(nestedJson));
        assertThat(resolver.pushed, contains(nestedJson));

        // target should be cleared after processing
        assertThat(jsonObj.getTarget(), nullValue());
    }
}
