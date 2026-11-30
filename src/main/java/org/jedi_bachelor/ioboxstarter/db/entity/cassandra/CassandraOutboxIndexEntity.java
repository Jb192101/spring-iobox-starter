package org.jedi_bachelor.ioboxstarter.db.entity.cassandra;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import org.jedi_bachelor.ioboxstarter.db.status.OutboxMessageStatus;
import org.springframework.data.cassandra.core.cql.PrimaryKeyType;
import org.springframework.data.cassandra.core.mapping.Column;
import org.springframework.data.cassandra.core.mapping.PrimaryKeyColumn;
import org.springframework.data.cassandra.core.mapping.Table;

import java.time.LocalDateTime;

@Table("outbox_messages_by_status")
@Getter
@Setter
@AllArgsConstructor
public class CassandraOutboxIndexEntity {

    @PrimaryKeyColumn(name = "status", type = PrimaryKeyType.PARTITIONED, ordinal = 0)
    private OutboxMessageStatus status;

    @PrimaryKeyColumn(name = "created_at", type = PrimaryKeyType.CLUSTERED, ordinal = 1)
    private LocalDateTime createdAt;

    @Column("message_id")
    private String messageId;
}
