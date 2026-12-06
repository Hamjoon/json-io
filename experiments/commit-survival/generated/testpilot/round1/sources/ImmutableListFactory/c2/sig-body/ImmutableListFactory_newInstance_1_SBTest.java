package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.SealableList;
import org.junit.Test;
import org.mockito.Mockito;
import java.util.Collections;
import java.util.function.Supplier;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.instanceOf;

public class ImmutableListFactory_newInstance_1_SBTest {

    @Test
    public void testNewInstance() {
        // Arrange
        ImmutableListFactory factory = new ImmutableListFactory();
        JsonObject jsonObject = new JsonObject();

        // Mock Resolver and its sealed supplier
        @SuppressWarnings("unchecked")
        Resolver resolver = Mockito.mock(Resolver.class);
        @SuppressWarnings("unchecked")
        Supplier<Object> sealedSupplier = Mockito.mock(Supplier.class);
        Mockito.when(sealedSupplier.get()).thenReturn(Collections.emptyList());
        Mockito.when(resolver.getSealedSupplier()).thenReturn(sealedSupplier);

        // Act
        Object result = factory.newInstance(java.util.List.class, jsonObject, resolver);

        // Assert
        assertNotNull("Factory should not return null", result);
        assertThat("Result should be a SealableList", result, instanceOf(SealableList.class));

        // Verify interactions
        Mockito.verify(resolver, Mockito.times(1)).getSealedSupplier();
        // The sealed supplier should not be invoked during construction (lazy sealing)
        Mockito.verify(sealedSupplier, Mockito.never()).get();
    }
}
