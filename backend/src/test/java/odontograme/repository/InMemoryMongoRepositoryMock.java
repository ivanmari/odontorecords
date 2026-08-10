package odontograme.repository;

import org.bson.types.ObjectId;
import org.springframework.data.domain.Example;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/**
 * List backed {@link MongoRepository} used by the tests. Subclasses only provide the accessors of the
 * entity fields the repositories query by, plus their own derived query methods.
 */
public abstract class InMemoryMongoRepositoryMock<T> implements MongoRepository<T, String> {

    private static final String DEFAULT_PATIENT_ID = "1982";

    protected final List<T> store = new ArrayList<>();

    protected abstract ObjectId idOf(T entity);

    protected abstract String patientIdOf(T entity);

    protected abstract void setPatientId(T entity, String patientId);

    protected List<T> filter(Predicate<T> predicate) {
        return store.stream().filter(predicate).collect(Collectors.toList());
    }

    protected Page<T> pageOf(List<T> list, Pageable pageable) {
        int start = (int) pageable.getOffset();
        int end = Math.min(start + pageable.getPageSize(), list.size());
        return new PageImpl<>(list.subList(Math.max(0, start), Math.max(start, end)), pageable, list.size());
    }

    protected List<T> findByPatientIdList(String patientId) {
        return filter(e -> patientId.equals(patientIdOf(e)));
    }

    protected Page<T> findByPatientIdPage(String patientId, Pageable pageable) {
        return pageOf(findByPatientIdList(patientId), pageable);
    }

    @Override
    public Optional<T> findById(String id) {
        return store.stream().filter(e -> idOf(e).toString().equals(id)).findFirst();
    }

    @Override
    public List<T> findAll(Sort sort) {
        return new ArrayList<>(store);
    }

    @Override
    public Page<T> findAll(Pageable pageable) {
        return pageOf(store, pageable);
    }

    @Override
    public <S extends T> S save(S entity) {
        if (patientIdOf(entity) == null) {
            setPatientId(entity, DEFAULT_PATIENT_ID);
        }
        store.removeIf(e -> idOf(e).equals(idOf(entity)));
        store.add(entity);
        return entity;
    }

    @Override
    public <S extends T> List<S> saveAll(Iterable<S> entities) {
        List<S> added = new ArrayList<>();
        for (S e : entities) {
            save(e);
            added.add(e);
        }
        return added;
    }

    @Override
    public <S extends T> S insert(S entity) {
        return save(entity);
    }

    @Override
    public <S extends T> List<S> insert(Iterable<S> entities) {
        return saveAll(entities);
    }

    @Override
    public boolean existsById(String s) {
        return findById(s).isPresent();
    }

    @Override
    public List<T> findAll() {
        return new ArrayList<>(store);
    }

    @Override
    public List<T> findAllById(Iterable<String> strings) {
        List<String> ids = new ArrayList<>();
        strings.forEach(ids::add);
        return filter(e -> ids.contains(idOf(e).toString()));
    }

    @Override
    public long count() {
        return store.size();
    }

    @Override
    public void deleteById(String s) {
        store.removeIf(e -> idOf(e).toString().equals(s));
    }

    @Override
    public void delete(T entity) {
        store.removeIf(e -> idOf(e).equals(idOf(entity)));
    }

    @Override
    public void deleteAll(Iterable<? extends T> entities) {
        entities.forEach(this::delete);
    }

    @Override
    public void deleteAll() {
        store.clear();
    }

    @Override
    public void deleteAllById(Iterable<? extends String> ids) {
        ids.forEach(this::deleteById);
    }

    // Example based queries are unused by the tests
    @Override
    public <S extends T> Optional<S> findOne(Example<S> example) {
        return Optional.empty();
    }

    @Override
    public <S extends T> List<S> findAll(Example<S> example) {
        return Collections.emptyList();
    }

    @Override
    public <S extends T> List<S> findAll(Example<S> example, Sort sort) {
        return Collections.emptyList();
    }

    @Override
    public <S extends T> Page<S> findAll(Example<S> example, Pageable pageable) {
        return new PageImpl<>(Collections.emptyList(), pageable, 0);
    }

    @Override
    public <S extends T> long count(Example<S> example) {
        return 0;
    }

    @Override
    public <S extends T> boolean exists(Example<S> example) {
        return false;
    }

    @Override
    public Object findBy(Example example, java.util.function.Function queryFunction) {
        return null;
    }
}
