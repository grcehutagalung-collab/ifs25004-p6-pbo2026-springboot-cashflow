package org.delcom.ifs18000springbootcashflow.adapter.repository;

import org.delcom.ifs18000springbootcashflow.domain.repository.IRepository;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Predicate;

/** Implementasi generik in-memory (untuk unit test tanpa database). */
public abstract class InMemoryRepository<T, ID> implements IRepository<T, ID> {
    protected final Map<ID, T> store = new LinkedHashMap<>();
    private int sequence = 0;

    protected int nextId() {
        return ++sequence;
    }

    @Override
    public Optional<T> findById(ID id) {
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public List<T> findAll() {
        return new ArrayList<>(store.values());
    }

    @Override
    public List<T> findBy(Predicate<T> predicate) {
        return store.values().stream().filter(predicate).toList();
    }

    @Override
    public boolean deleteById(ID id) {
        return store.remove(id) != null;
    }
}
