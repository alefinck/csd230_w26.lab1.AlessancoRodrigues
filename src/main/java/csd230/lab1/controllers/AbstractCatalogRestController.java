package csd230.lab1.controllers;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.function.Function;

public abstract class AbstractCatalogRestController<T, ID> {

    private final JpaRepository<T, ID> repository;
    private final Function<ID, RuntimeException> notFoundSupplier;

    protected AbstractCatalogRestController(JpaRepository<T, ID> repository,
                                            Function<ID, RuntimeException> notFoundSupplier) {
        this.repository = repository;
        this.notFoundSupplier = notFoundSupplier;
    }

    @GetMapping
    public List<T> all() {
        return repository.findAll();
    }

    @PostMapping
    public T create(@RequestBody T item) {
        return repository.save(item);
    }

    @GetMapping("/{id}")
    public T one(@PathVariable ID id) {
        return repository.findById(id).orElseThrow(() -> notFoundSupplier.apply(id));
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable ID id) {
        repository.deleteById(id);
    }

    protected T updateExisting(ID id, Function<T, T> updater) {
        return repository.findById(id)
                .map(updater)
                .map(repository::save)
                .orElseThrow(() -> notFoundSupplier.apply(id));
    }
}