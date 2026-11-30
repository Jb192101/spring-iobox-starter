package org.jedi_bachelor.ioboxstarter.db.adapter.cassandra;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.jedi_bachelor.ioboxstarter.db.domain.InboxMessage;
import org.jedi_bachelor.ioboxstarter.db.entity.cassandra.CassandraInboxIndexEntity;
import org.jedi_bachelor.ioboxstarter.db.entity.cassandra.CassandraInboxMessageEntity;
import org.jedi_bachelor.ioboxstarter.db.port.PortInboxRepository;
import org.jedi_bachelor.ioboxstarter.db.repository.cassandra.CassandraInboxIndexRepository;
import org.jedi_bachelor.ioboxstarter.db.repository.cassandra.CassandraInboxRepository;
import org.jedi_bachelor.ioboxstarter.db.status.InboxMessageStatus;

@RequiredArgsConstructor
public final class CassandraInboxAdapter implements PortInboxRepository {

  private final CassandraInboxRepository repository;

  private final CassandraInboxIndexRepository indexRepository;

  @Override
  public List<InboxMessage> findUnprocessedMessages() {
    List<String> messageIds = new ArrayList<>();
    messageIds.addAll(indexRepository.findByStatus(InboxMessageStatus.NEW).stream()
            .map(CassandraInboxIndexEntity::getMessageId).toList());
    messageIds.addAll(indexRepository.findByStatus(InboxMessageStatus.FAILED).stream()
            .map(CassandraInboxIndexEntity::getMessageId).toList());

    List<CassandraInboxMessageEntity> result = new ArrayList<>();
    for (String id : messageIds) {
      repository.findByMessageId(id).ifPresent(result::add);
    }

    return result.stream().map(CassandraInboxMappingUtil::toDomain).toList();
  }

  @Override
  public Optional<InboxMessage> findByMessageId(String messageId) {
    return repository.findByMessageId(messageId).map(CassandraInboxMappingUtil::toDomain);
  }

  @Override
  public InboxMessage save(InboxMessage message) {
    Optional<InboxMessage> oldMessageOpt = findByMessageId(message.getMessageId());

    if (oldMessageOpt.isPresent() && !oldMessageOpt.get().getStatus().equals(message.getStatus())) {
      InboxMessage old = oldMessageOpt.get();
      indexRepository.delete(new CassandraInboxIndexEntity(
              old.getStatus(),
              old.getCreatedAt(),
              old.getMessageId()
      ));
    }

    CassandraInboxMessageEntity entity = CassandraInboxMappingUtil.toEntity(message);
    CassandraInboxMessageEntity savedEntity = repository.save(entity);

    indexRepository.save(new CassandraInboxIndexEntity(
            savedEntity.getStatus(),
            savedEntity.getCreatedAt(),
            savedEntity.getMessageId()
    ));

    return CassandraInboxMappingUtil.toDomain(savedEntity);
  }

  @Override
  public void delete(InboxMessage message) {
    repository.deleteById(message.getMessageId());
    indexRepository.delete(new CassandraInboxIndexEntity(
            message.getStatus(),
            message.getCreatedAt(),
            message.getMessageId()
    ));
  }

  @Override
  public List<InboxMessage> findAll() {
    return repository.findAll().stream().map(CassandraInboxMappingUtil::toDomain).toList();
  }

  @Override
  public int deleteProcessedOlderThan(LocalDateTime olderThan) {
    throw new UnsupportedOperationException("Realisation based on TTL");
  }

  @Override
  public int deleteFailedMessages(int maxRetries) {
    throw new UnsupportedOperationException("Realisation based on TTL");
  }
}