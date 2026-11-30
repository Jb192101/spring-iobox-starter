package org.jedi_bachelor.ioboxstarter.db.repository.cassandra;

import org.jedi_bachelor.ioboxstarter.db.entity.cassandra.CassandraOutboxIndexEntity;
import org.jedi_bachelor.ioboxstarter.db.status.OutboxMessageStatus;
import org.springframework.data.cassandra.repository.CassandraRepository;

import java.util.List;

public interface CassandraOutboxIndexRepository extends CassandraRepository<CassandraOutboxIndexEntity, String> {

    List<CassandraOutboxIndexEntity> findByStatus(OutboxMessageStatus status);
}
