package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.*;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class MapResolver_traverseFields_2_SBTest {

    // Simple dummy target class – its actual content is irrelevant for the test
    private static class DummyTarget { }

    /**
     * Subclass of MapResolver that allows us to inject mocks for the protected
     * collaborators and capture calls to the protected {@code push} method.
     */
    private static class TestMapResolver extends MapResolver {
        private final ReadOptions readOptions;
        private final ReferenceTracker referenceTracker;
        private final Converter converter;
        final List<JsonObject> pushed = new ArrayList<>();

        public TestMapResolver(ReadOptions ro, ReferenceTracker rt, Converter cv) {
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

        @Override
        public Converter getConverter() {
            return converter;
        }

        @Override
        public void push(JsonObject obj) {
            pushed.add(obj);
        }
    }

    @Test
    public void testTraverseFields() {
        // ----- Mocks for collaborators -------------------------------------------------
        ReadOptions readOptions = Mockito.mock(ReadOptions.class);
        ReferenceTracker refTracker = Mockito.mock(ReferenceTracker.class);
        Converter converter = Mockito.mock(Converter.class);

        // ----- Target object -----------------------------------------------------------
        DummyTarget target = new DummyTarget();

        // ----- Main JsonObject ---------------------------------------------------------
        JsonObject mainObj = Mockito.mock(JsonObject.class);
        Mockito.when(mainObj.getTarget()).thenReturn(target);

        // ----- Prepare injectors --------------------------------------------------------
        Injector injectorForInject = Mockito.mock(Injector.class);
        Mockito.when(injectorForInject.getType()).thenReturn(Integer.class);

        Injector injectorForNonRef = Mockito.mock(Injector.class);
        Mockito.when(injectorForNonRef.getType()).thenReturn(String.class);

        Map<String, Injector> injectorMap = new HashMap<>();
        injectorMap.put("injectorField", injectorForInject);
        injectorMap.put("nonRefInjectField", injectorForNonRef);
        Mockito.when(readOptions.getDeepInjectorMap(DummyTarget.class)).thenReturn(injectorMap);

        // ----- Non‑referenceable class handling ----------------------------------------
        Mockito.when(readOptions.isNonReferenceableClass(String.class)).thenReturn(true);

        // ----- Converter behaviour ------------------------------------------------------
        Mockito.when(converter.isConversionSupportedFor(String.class, Integer.class)).thenReturn(true);
        Mockito.when(converter.convert("123", Integer.class)).thenReturn(123);
        Mockito.when(converter.convert("abc", String.class)).thenReturn("abcConverted");

        // ----- Reference handling -------------------------------------------------------
        JsonObject refJsonObj = Mockito.mock(JsonObject.class);
        Mockito.when(refJsonObj.getReferenceId()).thenReturn(null);
        Mockito.when(refTracker.getOrThrow(5L)).thenReturn(refJsonObj);

        // ----- Nested JsonObject (no reference) ----------------------------------------
        JsonObject nestedJsonObj = Mockito.mock(JsonObject.class);
        Mockito.when(nestedJsonObj.getReferenceId()).thenReturn(null);

        // ----- Non‑referenceable JsonObject (needs setValue) ---------------------------
        JsonObject nonRefJsonObj = Mockito.mock(JsonObject.class);
        Mockito.when(nonRefJsonObj.getReferenceId()).thenReturn(null);
        Mockito.when(nonRefJsonObj.getValue()).thenReturn("abc");

        // ----- Array value -------------------------------------------------------------
        Object[] arrayValue = new Object[]{"x", "y"};

        // ----- Build the entry set for the main JsonObject -----------------------------
        Map<Object, Object> entries = new LinkedHashMap<>();
        entries.put("nullField", null);
        entries.put("arrayField", arrayValue);
        entries.put("refField", refJsonObj);
        entries.put("nestedField", nestedJsonObj);
        entries.put("injectorField", "123");
        entries.put("nonRefInjectField", nonRefJsonObj);
        Mockito.when(mainObj.entrySet()).thenReturn(entries.entrySet());

        // ----- Stub put() to simply return null (we only verify the call) -------------
        Mockito.when(mainObj.put(Mockito.anyString(), Mockito.any())).thenReturn(null);

        // ----- Create the resolver ------------------------------------------------------
        TestMapResolver resolver = new TestMapResolver(readOptions, refTracker, converter);

        // ----- Execute the method under test -------------------------------------------
        resolver.traverseFields(mainObj);

        // ----- Verify behaviours -------------------------------------------------------
        // 1. null value
        Mockito.verify(mainObj).put("nullField", null);

        // 2. array handling – put the array and push a JsonObject wrapping it
        Mockito.verify(mainObj).put("arrayField", arrayValue);
        assertThat(resolver.pushed, hasSize(2));
        JsonObject pushedArrayObj = resolver.pushed.stream()
                .filter(o -> {
                    // The array wrapper is a real JsonObject (not a mock) – we can identify it
                    // by checking that its items are the same array instance.
                    try {
                        java.lang.reflect.Method m = o.getClass().getMethod("getItems");
                        Object[] items = (Object[]) m.invoke(o);
                        return items == arrayValue;
                    } catch (Exception e) {
                        return false;
                    }
                })
                .findFirst()
                .orElse(null);
        assertNotNull("Array wrapper JsonObject should have been pushed", pushedArrayObj);

        // 3. reference handling – the reference should be resolved and put
        Mockito.verify(mainObj).put("refField", refJsonObj);

        // 4. nested JsonObject without reference – should be pushed
        assertTrue("nestedJsonObj should have been pushed",
                resolver.pushed.contains(nestedJsonObj));

        // 5. injector conversion – String "123" -> Integer 123
        Mockito.verify(mainObj).put("injectorField", 123);
        Mockito.verify(converter).isConversionSupportedFor(String.class, Integer.class);
        Mockito.verify(converter).convert("123", Integer.class);

        // 6. non‑referenceable injector – setValue should be called with converted value
        Mockito.verify(nonRefJsonObj).setValue("abcConverted");
        Mockito.verify(converter).convert("abc", String.class);

        // 7. target cleared at the end
        Mockito.verify(mainObj).setTarget(null);
    }
}
