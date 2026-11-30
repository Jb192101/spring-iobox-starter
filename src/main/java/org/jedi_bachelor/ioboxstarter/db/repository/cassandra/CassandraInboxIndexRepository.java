package org.jedi_bachelor.ioboxstarter.db.repository.cassandra;

import org.jedi_bachelor.ioboxstarter.db.entity.cassandra.CassandraInboxIndexEntity;
import org.jedi_bachelor.ioboxstarter.db.status.InboxMessageStatus;
import org.springframework.data.cassandra.repository.CassandraRepository;

import java.util.List;

public interface CassandraInboxIndexRepository extends CassandraRepository<CassandraInboxIndexEntity, String> {

    List<CassandraInboxIndexEntity> findByStatus(InboxMessageStatus status);
}
