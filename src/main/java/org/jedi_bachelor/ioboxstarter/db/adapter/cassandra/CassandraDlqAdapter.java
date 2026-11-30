package org.jedi_bachelor.ioboxstarter.db.adapter.cassandra;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import lombok.RequiredArgsConstructor;
import org.jedi_bachelor.ioboxstarter.db.domain.DlqMessage;
import org.jedi_bachelor.ioboxstarter.db.entity.cassandra.CassandraDlqIndexEntity;
import org.jedi_bachelor.ioboxstarter.db.entity.cassandra.CassandraDlqMessageEntity;
import org.jedi_bachelor.ioboxstarter.db.port.PortDlqRepository;
import org.jedi_bachelor.ioboxstarter.db.repository.cassandra.CassandraDlqIndexRepository;
import org.jedi_bachelor.ioboxstarter.db.repository.cassandra.CassandraDlqRepository;
import org.jedi_bachelor.ioboxstarter.db.status.DeadLetterStatus;

@RequiredArgsConstructor
public final class CassandraDlqAdapter implements PortDlqRepository {

    private final CassandraDlqRepository repository;

    private final CassandraDlqIndexRepository indexRepository;

    @Override
    public List<DlqMessage> findUnpublishedMessages() {
        List<String> messageIds = indexRepository.findByStatus(DeadLetterStatus.NEW).stream()
                .map(CassandraDlqIndexEntity::getMessageId).toList();

        List<CassandraDlqMessageEntity> result = new ArrayList<>();
        for (String id : messageIds) {
            repository.findByMessageId(id).ifPresent(result::add);
        }

        return result.stream().map(CassandraDlqMappingUtil::toDomain).toList();
    }

    @Override
    public DlqMessage save(DlqMessage message) {
        Optional<CassandraDlqMessageEntity> oldMessageOpt = repository.findByMessageId(message.getMessageId());

        if (oldMessageOpt.isPresent() && !oldMessageOpt.get().getStatus().equals(message.getStatus())) {
            CassandraDlqMessageEntity old = oldMessageOpt.get();
            indexRepository.delete(new CassandraDlqIndexEntity(
                    old.getStatus(),
                    old.getCreatedAt(),
                    old.getMessageId()
            ));
        }

        CassandraDlqMessageEntity entity = CassandraDlqMappingUtil.toEntity(message);
        CassandraDlqMessageEntity savedEntity = repository.save(entity);

        indexRepository.save(new CassandraDlqIndexEntity(
                savedEntity.getStatus(),
                savedEntity.getCreatedAt(),
                savedEntity.getMessageId()
        ));

        return CassandraDlqMappingUtil.toDomain(savedEntity);
    }

    @Override
    public void delete(DlqMessage message) {
        repository.deleteById(message.getMessageId());
        indexRepository.delete(new CassandraDlqIndexEntity(
                message.getStatus(),
                message.getCreatedAt(),
                message.getMessageId()
        ));
    }

    @Override
    public List<DlqMessage> findAll() {
        return repository.findAll().stream()
                .map(CassandraDlqMappingUtil::toDomain).toList();
    }
}