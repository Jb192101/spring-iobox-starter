package org.jedi_bachelor.ioboxstarter.db.entity.cassandra;

import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.jedi_bachelor.ioboxstarter.db.status.InboxMessageStatus;
import org.springframework.data.cassandra.core.cql.PrimaryKeyType;
import org.springframework.data.cassandra.core.mapping.Column;
import org.springframework.data.cassandra.core.mapping.PrimaryKeyColumn;
import org.springframework.data.cassandra.core.mapping.Table;

@Table("inbox_messages_by_status")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CassandraInboxIndexEntity {

    @PrimaryKeyColumn(name = "status", type = PrimaryKeyType.PARTITIONED, ordinal = 0)
    private InboxMessageStatus status;

    @PrimaryKeyColumn(name = "created_at", type = PrimaryKeyType.CLUSTERED, ordinal = 1)
    private LocalDateTime createdAt;

    @Column("message_id")
    private String messageId;
}
