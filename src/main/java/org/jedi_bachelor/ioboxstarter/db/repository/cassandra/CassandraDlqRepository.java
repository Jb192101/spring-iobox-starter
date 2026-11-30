package org.jedi_bachelor.ioboxstarter.db.repository.cassandra;

import org.jedi_bachelor.ioboxstarter.db.entity.cassandra.CassandraDlqMessageEntity;
import org.springframework.data.cassandra.repository.CassandraRepository;
import org.springframework.data.cassandra.repository.Query;

import java.util.Optional;

public interface CassandraDlqRepository extends CassandraRepository<CassandraDlqMessageEntity, String> {

    @Query("SELECT * FROM dlq_messages WHERE message_id = ?0")
    Optional<CassandraDlqMessageEntity> findByMessageId(String messageId);
}