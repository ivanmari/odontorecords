package odontograme.repository;

import odontograme.bookkeeping.Charge;
import org.bson.types.ObjectId;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public class ChargeRepositoryMock extends InMemoryMongoRepositoryMock<Charge> implements ChargeRepository {

    @Override
    protected ObjectId idOf(Charge entity) {
        return entity.getId();
    }

    @Override
    protected String patientIdOf(Charge entity) {
        return entity.getPatientId();
    }

    @Override
    protected void setPatientId(Charge entity, String patientId) {
        entity.setPatientId(patientId);
    }

    @Override
    public Page<Charge> findByPatientId(String id, Pageable p) {
        return findByPatientIdPage(id, p);
    }

    @Override
    public List<Charge> findByPatientId(String id) {
        return findByPatientIdList(id);
    }
}
