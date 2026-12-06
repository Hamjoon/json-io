package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.mockito.Mockito.*;

public class Resolver_traverseSpecificType_6_SBTest {

    @Test
    public void testTraverseSpecificType() {
        // Create a mock of Resolver that calls real methods unless they are stubbed.
        Resolver resolver = mock(Resolver.class, CALLS_REAL_METHODS);

        // Stub internal traversal methods to do nothing (avoid side‑effects).
        doNothing().when(resolver).traverseArray(Mockito.any(JsonObject.class));
        doNothing().when(resolver).traverseCollection(Mockito.any(JsonObject.class));
        doNothing().when(resolver).traverseMap(Mockito.any(JsonObject.class));
        doNothing().when(resolver).traverseFields(Mockito.any(JsonObject.class));

        // ---------- 1. Array branch ----------
        JsonObject arrayObj = mock(JsonObject.class);
        when(arrayObj.isArray()).thenReturn(true);
        when(arrayObj.isCollection()).thenReturn(false);
        when(arrayObj.isMap()).thenReturn(false);

        resolver.traverseSpecificType(arrayObj);
        verify(resolver, times(1)).traverseArray(arrayObj);
        verify(resolver, never()).traverseCollection(Mockito.any(JsonObject.class));
        verify(resolver, never()).traverseMap(Mockito.any(JsonObject.class));
        verify(resolver, never()).traverseFields(Mockito.any(JsonObject.class));

        // ---------- 2. Collection branch ----------
        JsonObject collObj = mock(JsonObject.class);
        when(collObj.isArray()).thenReturn(false);
        when(collObj.isCollection()).thenReturn(true);
        when(collObj.isMap()).thenReturn(false);

        resolver.traverseSpecificType(collObj);
        verify(resolver, times(1)).traverseCollection(collObj);
        verify(resolver, never()).traverseArray(Mockito.any(JsonObject.class));
        verify(resolver, never()).traverseMap(Mockito.any(JsonObject.class));
        verify(resolver, never()).traverseFields(Mockito.any(JsonObject.class));

        // ---------- 3. Map branch ----------
        JsonObject mapObj = mock(JsonObject.class);
        when(mapObj.isArray()).thenReturn(false);
        when(mapObj.isCollection()).thenReturn(false);
        when(mapObj.isMap()).thenReturn(true);

        resolver.traverseSpecificType(mapObj);
        verify(resolver, times(1)).traverseMap(mapObj);
        verify(resolver, never()).traverseArray(Mockito.any(JsonObject.class));
        verify(resolver, never()).traverseCollection(Mockito.any(JsonObject.class));
        verify(resolver, never()).traverseFields(Mockito.any(JsonObject.class));

        // ---------- 4. Special factory returns a non‑null object ----------
        JsonObject factoryObj = mock(JsonObject.class);
        when(factoryObj.isArray()).thenReturn(false);
        when(factoryObj.isCollection()).thenReturn(false);
        when(factoryObj.isMap()).thenReturn(false);
        Object special = new Object();
        doReturn(special).when(resolver).readWithFactoryIfExists(factoryObj, null);

        resolver.traverseSpecificType(factoryObj);
        verify(factoryObj, times(1)).setTarget(special);
        verify(resolver, never()).traverseFields(factoryObj);

        // ---------- 5. No factory, fallback to field traversal ----------
        JsonObject fieldObj = mock(JsonObject.class);
        when(fieldObj.isArray()).thenReturn(false);
        when(fieldObj.isCollection()).thenReturn(false);
        when(fieldObj.isMap()).thenReturn(false);
        doReturn(null).when(resolver).readWithFactoryIfExists(fieldObj, null);

        resolver.traverseSpecificType(fieldObj);
        verify(resolver, times(1)).traverseFields(fieldObj);
        verify(fieldObj, never()).setTarget(Mockito.any());
    }
}
