package org.cyclops.cyclopscore.ingredient.collection;

import com.google.common.base.Function;
import com.google.common.collect.Iterators;
import org.cyclops.commoncapabilities.api.ingredient.IIngredientMatcher;
import org.cyclops.commoncapabilities.api.ingredient.IngredientComponent;

import javax.annotation.Nullable;
import java.math.BigInteger;
import java.util.Iterator;
import java.util.Map;

/**
 * An ingredient collection that stores the collection as an {@link IIngredientMap}
 * where instances are stored as keys and their amounts as values.
 * By default, a {@link IngredientHashMap} will be used as internal map.
 *
 * Note: This uses slightly different semantics compared to the {@link IIngredientCollection} interface.
 * For instance, multiple instances that are equal (ignoring quantity) are combined by this collection.
 *
 * Optionally, negative quantities can be allowed,
 * which means that even if an instance is not present,
 * it can still be removed, but it will result in a negative quantity.
 *
 * Quantities that do not fit in a long are reported as {@link Long#MAX_VALUE} (or {@link Long#MIN_VALUE}),
 * but are still tracked exactly, so that removing instances later on results in the correct quantity again.
 *
 * @param <T> The instance type.
 * @param <M> The matching condition parameter.
 */
public class IngredientCollectionPrototypeMap<T, M> extends IngredientCollectionAdapter<T, M>
        implements IIngredientCollapsedCollectionMutable<T, M> {

    private final IIngredientMapMutable<T, M, Long> ingredients;
    private final boolean negativeQuantities;
    // Exact quantities of the prototypes that overflowed, for which the map above holds a saturated value
    @Nullable
    private IIngredientMapMutable<T, M, BigInteger> exactQuantities;

    public IngredientCollectionPrototypeMap(IngredientComponent<T, M> component) {
        this(component, false);
    }

    public IngredientCollectionPrototypeMap(IngredientComponent<T, M> component, boolean negativeQuantities) {
        this(component, negativeQuantities, new IngredientHashMap<>(component));
    }

    public IngredientCollectionPrototypeMap(IngredientComponent<T, M> component, boolean negativeQuantities,
                                            IIngredientMapMutable<T, M, Long> map) {
        super(component);
        this.ingredients = map;
        this.negativeQuantities = negativeQuantities;
        if (getComponent().getPrimaryQuantifier() == null) {
            throw new IllegalArgumentException("Quantitative grouping requires a primary quantifier on the component type.");
        }
    }

    @Override
    public boolean add(T instance) {
        IIngredientMatcher<T, M> matcher = getComponent().getMatcher();
        T prototype = getPrototype(instance);
        long quantity = matcher.getQuantity(instance);
        if (!hasExactQuantity(prototype)) {
            try {
                // Computed in one call so the prototype is hashed once rather than once to read and once
                // to write. Hashing a prototype is the dominant cost here for component-bearing instances.
                ingredients.compute(prototype, (key, value) -> {
                    long existingValue = value == null ? 0 : value;
                    long newValue = Math.addExact(existingValue, quantity);
                    return newValue == 0 ? null : newValue;
                });
                return true;
            } catch (ArithmeticException e) {
                // The map is left unchanged, so continue with exact quantities below
            }
        }
        setExactQuantity(prototype, getExactQuantity(prototype).add(BigInteger.valueOf(quantity)));
        return true;
    }

    @Override
    public boolean remove(T instance) {
        IIngredientMatcher<T, M> matcher = getComponent().getMatcher();
        T prototype = getPrototype(instance);
        long currentValue = matcher.getQuantity(instance);
        if (!hasExactQuantity(prototype)) {
            boolean[] removed = new boolean[1];
            try {
                ingredients.compute(prototype, (key, value) -> {
                    long existingValue = value == null ? 0 : value;
                    if (currentValue == existingValue) {
                        removed[0] = true;
                        return null;
                    } else if (currentValue < existingValue || isNegativeQuantities()) {
                        long newValue = Math.subtractExact(existingValue, currentValue);
                        removed[0] = true;
                        return newValue;
                    }
                    return value;
                });
                return removed[0];
            } catch (ArithmeticException e) {
                // The map is left unchanged, so continue with exact quantities below
            }
        }
        BigInteger existingValue = getExactQuantity(prototype);
        BigInteger value = BigInteger.valueOf(currentValue);
        if (value.compareTo(existingValue) <= 0 || isNegativeQuantities()) {
            setExactQuantity(prototype, existingValue.subtract(value));
            return true;
        }
        return false;
    }

    @Override
    public boolean contains(T instance) {
        IIngredientMatcher<T, M> matcher = getComponent().getMatcher();
        T prototype = getPrototype(instance);
        Long value = ingredients.get(prototype);
        long existingValue = value == null ? 0 : value;
        long currentValue = matcher.getQuantity(instance);
        return currentValue == existingValue;
    }

    @Override
    public boolean contains(T instance, M matchCondition) {
        IIngredientMatcher<T, M> matcher = getComponent().getMatcher();

        // If we have an exact match condition, we can avoid iteration.
        if (matcher.getExactMatchCondition().equals(matchCondition)) {
            return contains(instance);
        }

        T prototype = getPrototype(instance);
        Iterator<Map.Entry<T, Long>> it = ingredients.iterator(prototype, matchCondition);
        boolean exactMatch = getComponent().getPrimaryQuantifier() != null && matcher.hasCondition(matchCondition, getComponent().getPrimaryQuantifier().getMatchCondition());
        while (it.hasNext()) {
            Long value = it.next().getValue();
            long existingValue = value == null ? 0 : value;
            long currentValue = matcher.getQuantity(instance);
            if (exactMatch ? currentValue == existingValue : currentValue <= existingValue) {
                return true;
            }
        }
        return false;
    }

    @Override
    public void clear() {
        ingredients.clear();
        exactQuantities = null;
    }

    @Override
    public int size() {
        return ingredients.size();
    }

    @Override
    public Iterator<T> iterator() {
        return Iterators.transform(ingredients.iterator(), new QuantityApplier<>(getComponent()));
    }

    @Override
    public Iterator<T> iterator(T instance, M matchCondition) {
        IIngredientMatcher<T, M> matcher = getComponent().getMatcher();
        if (!matcher.hasCondition(matchCondition, getComponent().getPrimaryQuantifier().getMatchCondition())) {
            return Iterators.transform(ingredients.iterator(instance, matchCondition), new QuantityApplier<>(getComponent()));
        }
        return super.iterator(instance, matchCondition);
    }

    /**
     * @return An iterator over all available counted prototypes.
     *         This will contain all non-zero quantity instances, but with a quantity of 1.
     */
    public Iterator<Map.Entry<T, Long>> prototypeIterator() {
        return ingredients.iterator();
    }

    /**
     * @param instance An instance.
     * @param matchCondition A match condition.
     * @return An iterator over all available counted prototypes under the given match conditions.
     *         This will contain all non-zero quantity instances, but with a quantity of 1.
     */
    public Iterator<Map.Entry<T, Long>> prototypeIterator(T instance, M matchCondition) {
        return ingredients.iterator(getPrototype(instance), matchCondition);
    }

    protected T getPrototype(T instance) {
        IIngredientMatcher<T, M> matcher = getComponent().getMatcher();
        return matcher.withQuantity(instance, 1);
    }

    @Override
    public void setQuantity(T instance, long quantity) {
        T prototype = getPrototype(instance);
        if (exactQuantities != null) {
            exactQuantities.remove(prototype);
        }
        if (quantity != 0) {
            ingredients.put(prototype, quantity);
        } else {
            ingredients.remove(prototype);
        }
    }

    @Override
    public long getQuantity(T instance) {
        Long count = ingredients.get(getPrototype(instance));
        return count == null ? 0 : count;
    }

    /**
     * @return If negative quantities are allowed in this collection.
     */
    public boolean isNegativeQuantities() {
        return negativeQuantities;
    }

    protected boolean hasExactQuantity(T prototype) {
        return exactQuantities != null && !exactQuantities.isEmpty() && exactQuantities.containsKey(prototype);
    }

    protected BigInteger getExactQuantity(T prototype) {
        Long value = ingredients.get(prototype);
        long saturatedValue = value == null ? 0 : value;
        if (exactQuantities != null) {
            BigInteger exactValue = exactQuantities.get(prototype);
            if (exactValue != null) {
                if (saturatedValue == saturate(exactValue)) {
                    return exactValue;
                }
                // The prototype was changed through the map directly, for example by an iterator
                exactQuantities.remove(prototype);
            }
        }
        return BigInteger.valueOf(saturatedValue);
    }

    protected void setExactQuantity(T prototype, BigInteger quantity) {
        if (quantity.bitLength() < Long.SIZE) {
            if (exactQuantities != null) {
                exactQuantities.remove(prototype);
            }
            long value = quantity.longValue();
            if (value == 0) {
                ingredients.remove(prototype);
            } else {
                ingredients.put(prototype, value);
            }
        } else {
            if (exactQuantities == null) {
                exactQuantities = new IngredientHashMap<>(getComponent());
            }
            exactQuantities.put(prototype, quantity);
            ingredients.put(prototype, saturate(quantity));
        }
    }

    protected static long saturate(BigInteger quantity) {
        if (quantity.bitLength() < Long.SIZE) {
            return quantity.longValue();
        }
        return quantity.signum() > 0 ? Long.MAX_VALUE : Long.MIN_VALUE;
    }

    protected static class QuantityApplier<T, M> implements Function<Map.Entry<T, Long>, T> {

        private final IIngredientMatcher<T, M> matcher;

        public QuantityApplier(IngredientComponent<T, M> component) {
            this.matcher = component.getMatcher();
        }

        @Nullable
        @Override
        public T apply(@Nullable Map.Entry<T, Long> input) {
            Long value = input.getValue();
            long quantity = Math.min(matcher.getMaximumQuantity(), value == null ? 0 : value);
            return matcher.withQuantity(input.getKey(), quantity);
        }
    }
}
