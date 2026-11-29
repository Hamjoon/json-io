package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.SealedSupplier;
import com.cedarsoftware.io.collections.SealableList;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Collections;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.instanceOf;
import static org.mockito.Mockito.never;

/**
 * Fixed test for {@link ImmutableListFactory#newInstance(Class, JsonObject, Resolver)}.
 * <p>
 * The original test failed because:
 * <ul>
 *   <li> {@code SealableList} does not exist in {@code com.cedarsoftware.io}; it lives in {@code com.cedarsoftware.io.collections}.</li>
 *   <li> {@code Resolver#getSealedSupplier()} returns a {@code SealedSupplier}, not a generic {@code Supplier}.</li>
 *   <li> The mock therefore had to be of type {@code SealedSupplier} and stubbed accordingly.</li>
 * </ul>
 * This version imports the correct classes and uses the proper mock type, allowing the test to compile
 * and verify the lazy‑sealing behaviour of {@code ImmutableListFactory}.
 */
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
        SealedSupplier sealedSupplier = Mockito.mock(SealedSupplier.class);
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
        Mockito.verify(sealedSupplier, never()).get();
    }
}
