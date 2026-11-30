package org.jedi_bachelor.ioboxstarter.db.adapter.cassandra;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.jedi_bachelor.ioboxstarter.db.domain.OutboxMessage;
import org.jedi_bachelor.ioboxstarter.db.entity.cassandra.CassandraOutboxIndexEntity;
import org.jedi_bachelor.ioboxstarter.db.entity.cassandra.CassandraOutboxMessageEntity;
import org.jedi_bachelor.ioboxstarter.db.port.PortOutboxRepository;
import org.jedi_bachelor.ioboxstarter.db.repository.cassandra.CassandraOutboxIndexRepository;
import org.jedi_bachelor.ioboxstarter.db.repository.cassandra.CassandraOutboxRepository;
import org.jedi_bachelor.ioboxstarter.db.status.OutboxMessageStatus;

@RequiredArgsConstructor
public final class CassandraOutboxAdapter implements PortOutboxRepository {

    private final CassandraOutboxRepository repository;

    private final CassandraOutboxIndexRepository indexRepository;

    @Override
    public List<OutboxMessage> findUnpublishedOrderByCreatedAtAsc() {
        List<String> messageIds = new ArrayList<>();
        messageIds.addAll(indexRepository.findByStatus(OutboxMessageStatus.NEW).stream()
                .map(CassandraOutboxIndexEntity::getMessageId).toList());
        messageIds.addAll(indexRepository.findByStatus(OutboxMessageStatus.FAILED).stream()
                .map(CassandraOutboxIndexEntity::getMessageId).toList());

        List<CassandraOutboxMessageEntity> result = new ArrayList<>();
        for (String id : messageIds) {
            repository.findByMessageId(id).ifPresent(result::add);
        }

        return result.stream()
                .sorted(Comparator.comparing(CassandraOutboxMessageEntity::getCreatedAt))
                .map(CassandraOutboxMappingUtil::toDomain).toList();
    }

    @Override
    public List<OutboxMessage> findLatestUnpublishedMessages() {
        List<String> messageIds = new ArrayList<>();
        messageIds.addAll(indexRepository.findByStatus(OutboxMessageStatus.NEW).stream()
                .map(CassandraOutboxIndexEntity::getMessageId).toList());
        messageIds.addAll(indexRepository.findByStatus(OutboxMessageStatus.FAILED).stream()
                .map(CassandraOutboxIndexEntity::getMessageId).toList());

        List<CassandraOutboxMessageEntity> result = new ArrayList<>();
        for (String id : messageIds) {
            repository.findByMessageId(id).ifPresent(result::add);
        }

        return result.stream()
                .sorted((a, b) -> b.getCreatedAt().compareTo(a.getCreatedAt()))
                .limit(100)
                .map(CassandraOutboxMappingUtil::toDomain).toList();
    }

    @Override
    public int deleteProcessedOlderThan(LocalDateTime olderThan) {
        throw new UnsupportedOperationException("Realisation based on TTL");
    }

    @Override
    public int deleteFailedMessages(int maxRetries) {
        throw new UnsupportedOperationException("Realisation based on TTL");
    }

    @Override
    public Optional<OutboxMessage> findByMessageId(String messageId) {
        return repository.findByMessageId(messageId).map(CassandraOutboxMappingUtil::toDomain);
    }

    @Override
    public OutboxMessage save(OutboxMessage message) {
        Optional<OutboxMessage> oldMessageOpt = findByMessageId(message.getMessageId());

        if (oldMessageOpt.isPresent() && !oldMessageOpt.get().getStatus().equals(message.getStatus())) {
            OutboxMessage old = oldMessageOpt.get();
            indexRepository.delete(new CassandraOutboxIndexEntity(
                    old.getStatus(),
                    old.getCreatedAt(),
                    old.getMessageId()
            ));
        }

        CassandraOutboxMessageEntity entity = CassandraOutboxMappingUtil.toEntity(message);
        CassandraOutboxMessageEntity savedEntity = repository.save(entity);

        indexRepository.save(new CassandraOutboxIndexEntity(
                savedEntity.getStatus(),
                savedEntity.getCreatedAt(),
                savedEntity.getMessageId()
        ));

        return CassandraOutboxMappingUtil.toDomain(savedEntity);
    }

    @Override
    public void delete(OutboxMessage message) {
        repository.deleteById(message.getMessageId());

        indexRepository.delete(new CassandraOutboxIndexEntity(
                message.getStatus(),
                message.getCreatedAt(),
                message.getMessageId()
        ));
    }

    @Override
    public List<OutboxMessage> findAll() {
        return repository.findAll().stream()
                .map(CassandraOutboxMappingUtil::toDomain).toList();
    }
}
