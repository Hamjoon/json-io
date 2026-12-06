package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;
import org.mockito.ArgumentMatchers;

public class Resolver_traverseSpecificType_6_SBTest {

    @Test
    public void testTraverseSpecificType() {
        // Create a spy of Resolver that calls real methods (Resolver is abstract)
        Resolver resolverSpy = mock(Resolver.class, CALLS_REAL_METHODS);

        // ---------- 1. Array branch ----------
        JsonObject arrayObj = mock(JsonObject.class);
        when(arrayObj.isArray()).thenReturn(true);
        when(arrayObj.isCollection()).thenReturn(false);
        when(arrayObj.isMap()).thenReturn(false);

        resolverSpy.traverseSpecificType(arrayObj);

        verify(resolverSpy, times(1)).traverseArray(arrayObj);
        verify(resolverSpy, never()).traverseCollection(ArgumentMatchers.any(JsonObject.class));
        verify(resolverSpy, never()).traverseMap(ArgumentMatchers.any(JsonObject.class));
        verify(resolverSpy, never()).traverseFields(ArgumentMatchers.any(JsonObject.class));
        verify(resolverSpy, never()).readWithFactoryIfExists(ArgumentMatchers.any(JsonObject.class), any());

        // ---------- 2. Collection branch ----------
        JsonObject collObj = mock(JsonObject.class);
        when(collObj.isArray()).thenReturn(false);
        when(collObj.isCollection()).thenReturn(true);
        when(collObj.isMap()).thenReturn(false);

        resolverSpy.traverseSpecificType(collObj);

        verify(resolverSpy, times(1)).traverseCollection(collObj);
        verify(resolverSpy, never()).traverseArray(ArgumentMatchers.any(JsonObject.class));
        verify(resolverSpy, never()).traverseMap(ArgumentMatchers.any(JsonObject.class));
        verify(resolverSpy, never()).traverseFields(ArgumentMatchers.any(JsonObject.class));
        verify(resolverSpy, never()).readWithFactoryIfExists(ArgumentMatchers.any(JsonObject.class), any());

        // ---------- 3. Map branch ----------
        JsonObject mapObj = mock(JsonObject.class);
        when(mapObj.isArray()).thenReturn(false);
        when(mapObj.isCollection()).thenReturn(false);
        when(mapObj.isMap()).thenReturn(true);

        resolverSpy.traverseSpecificType(mapObj);

        verify(resolverSpy, times(1)).traverseMap(mapObj);
        verify(resolverSpy, never()).traverseArray(ArgumentMatchers.any(JsonObject.class));
        verify(resolverSpy, never()).traverseCollection(ArgumentMatchers.any(JsonObject.class));
        verify(resolverSpy, never()).traverseFields(ArgumentMatchers.any(JsonObject.class));
        verify(resolverSpy, never()).readWithFactoryIfExists(ArgumentMatchers.any(JsonObject.class), any());

        // ---------- 4. Special factory branch ----------
        JsonObject specialObj = mock(JsonObject.class);
        when(specialObj.isArray()).thenReturn(false);
        when(specialObj.isCollection()).thenReturn(false);
        when(specialObj.isMap()).thenReturn(false);
        Object specialInstance = new Object();

        // Stub the factory lookup to return a non‑null object
        doReturn(specialInstance).when(resolverSpy).readWithFactoryIfExists(specialObj, null);

        resolverSpy.traverseSpecificType(specialObj);

        verify(resolverSpy, times(1)).readWithFactoryIfExists(specialObj, null);
        verify(specialObj, times(1)).setTarget(specialInstance);
        verify(resolverSpy, never()).traverseFields(ArgumentMatchers.any(JsonObject.class));

        // ---------- 5. Default field traversal ----------
        JsonObject fieldObj = mock(JsonObject.class);
        when(fieldObj.isArray()).thenReturn(false);
        when(fieldObj.isCollection()).thenReturn(false);
        when(fieldObj.isMap()).thenReturn(false);
        // Factory returns null, forcing field traversal
        doReturn(null).when(resolverSpy).readWithFactoryIfExists(fieldObj, null);

        resolverSpy.traverseSpecificType(fieldObj);

        verify(resolverSpy, times(1)).readWithFactoryIfExists(fieldObj, null);
        verify(resolverSpy, times(1)).traverseFields(fieldObj);
        verify(fieldObj, never()).setTarget(any());
    }
}
