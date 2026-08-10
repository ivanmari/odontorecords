package odontograme.repository;

import odontograme.bookkeeping.Installment;
import org.bson.types.ObjectId;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public class InstallmentRepositoryMock extends InMemoryMongoRepositoryMock<Installment> implements InstallmentRepository {

    @Override
    protected ObjectId idOf(Installment entity) {
        return entity.getId();
    }

    @Override
    protected String patientIdOf(Installment entity) {
        return entity.getPatientId();
    }

    @Override
    protected void setPatientId(Installment entity, String patientId) {
        entity.setPatientId(patientId);
    }

    @Override
    public Page<Installment> findByPatientId(String id, Pageable p) {
        return findByPatientIdPage(id, p);
    }

    @Override
    public List<Installment> findByPatientId(String id) {
        return findByPatientIdList(id);
    }

    @Override
    public Page<Installment> findByChargeId(String chargeId, Pageable p) {
        return pageOf(findByChargeId(chargeId), p);
    }

    @Override
    public List<Installment> findByChargeId(String chargeId) {
        return filter(i -> chargeId.equals(i.getChargeId().toString()));
    }
}
