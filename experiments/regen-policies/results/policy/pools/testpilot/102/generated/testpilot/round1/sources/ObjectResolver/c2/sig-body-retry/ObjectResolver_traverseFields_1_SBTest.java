package com.cedarsoftware.io;

import com.cedarsoftware.io.ObjectResolver;
import com.cedarsoftware.io.reflect.Injector;
import com.cedarsoftware.io.missing.MissingFieldHandler;
import com.cedarsoftware.io.reference.ReferenceTracker;
import com.cedarsoftware.io.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.AbstractMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ObjectResolver_traverseFields_1_SBTest {

    /** Simple bean used as the target of the JsonObject */
    public static class TestBean {
        public String field;
    }

    @Test
    public void testTraverseFields() {
        // ----- Arrange -------------------------------------------------------
        // 1. Create a target bean instance.
        TestBean bean = new TestBean();

        // 2. Create a mock JsonObject.
        JsonObject jsonObj = mock(JsonObject.class);
        when(jsonObj.isFinished()).thenReturn(false);
        when(jsonObj.getTarget()).thenReturn(bean);
        // setFinished() is void – just verify later that it was called.
        doNothing().when(jsonObj).setFinished();

        // 3. Prepare entries: one with a matching injector, one without.
        Map.Entry<Object, Object> withInjector = new AbstractMap.SimpleEntry<>("field", "value1");
        Map.Entry<Object, Object> withoutInjector = new AbstractMap.SimpleEntry<>("missing", "value2");
        Set<Map.Entry<Object, Object>> entrySet = new HashSet<>();
        entrySet.add(withInjector);
        entrySet.add(withoutInjector);
        when(jsonObj.entrySet()).thenReturn(entrySet);

        // 4. Mock an Injector that will be returned for the key "field".
        Injector injector = mock(Injector.class);

        // 5. Mock ReadOptions to supply the injector map and a non‑null missing‑field handler.
        ReadOptions readOptions = mock(ReadOptions.class);
        Map<String, Injector> injectorMap = new HashMap<>();
        injectorMap.put("field", injector);
        when(readOptions.getDeepInjectorMap(TestBean.class)).thenReturn(injectorMap);
        // any non‑null MissingFieldHandler works as a placeholder
        MissingFieldHandler missingHandler = mock(MissingFieldHandler.class);
        when(readOptions.getMissingFieldHandler()).thenReturn(missingHandler);

        // 6. Mock the other collaborators required by ObjectResolver's constructor.
        ReferenceTracker referenceTracker = mock(ReferenceTracker.class);
        Converter converter = mock(Converter.class);

        // 7. Spy on ObjectResolver so we can verify protected method calls.
        ObjectResolver resolver = Mockito.spy(new ObjectResolver(readOptions, referenceTracker, converter));
        // Stub the protected getReadOptions() to return our mock (defensive, though the constructor already stores it).
        doReturn(readOptions).when(resolver).getReadOptions();

        // ----- Act -----------------------------------------------------------
        resolver.traverseFields(jsonObj);

        // ----- Assert --------------------------------------------------------
        // Verify that JsonObject was marked as finished.
        verify(jsonObj, times(1)).setFinished();

        // Verify that assignField was called for the entry that had an injector.
        verify(resolver, times(1)).assignField(eq(jsonObj), eq(injector), eq("value1"));

        // Verify that handleMissingField was called for the entry without an injector.
        verify(resolver, times(1)).handleMissingField(eq(jsonObj), eq("value2"), eq("missing"));
    }
}
