package org.jedi_bachelor.ioboxstarter.db.repository.cassandra;

import org.jedi_bachelor.ioboxstarter.db.entity.cassandra.CassandraOutboxMessageEntity;
import org.springframework.data.cassandra.repository.CassandraRepository;
import org.springframework.data.cassandra.repository.Query;

import java.util.Optional;

public interface CassandraOutboxRepository
    extends CassandraRepository<CassandraOutboxMessageEntity, String> {

    @Query("SELECT * FROM outbox_messages WHERE message_id = ?0")
    Optional<CassandraOutboxMessageEntity> findByMessageId(String messageId);
}
