package org.jedi_bachelor.ioboxstarter.db.repository.cassandra;

import org.jedi_bachelor.ioboxstarter.db.entity.cassandra.CassandraDlqIndexEntity;
import org.jedi_bachelor.ioboxstarter.db.status.DeadLetterStatus;
import org.springframework.data.cassandra.repository.CassandraRepository;

import java.util.List;

public interface CassandraDlqIndexRepository extends CassandraRepository<CassandraDlqIndexEntity, String> {

    List<CassandraDlqIndexEntity> findByStatus(DeadLetterStatus status);
}
