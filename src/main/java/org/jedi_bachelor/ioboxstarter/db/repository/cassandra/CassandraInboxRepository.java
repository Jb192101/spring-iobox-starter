package org.jedi_bachelor.ioboxstarter.db.repository.cassandra;

import org.jedi_bachelor.ioboxstarter.db.entity.cassandra.CassandraInboxMessageEntity;
import org.springframework.data.cassandra.repository.CassandraRepository;
import org.springframework.data.cassandra.repository.Query;

import java.util.Optional;

public interface CassandraInboxRepository
    extends CassandraRepository<CassandraInboxMessageEntity, String> {

    @Query("SELECT * FROM inbox_messages WHERE message_id = ?0")
    Optional<CassandraInboxMessageEntity> findByMessageId(String messageId);
}
