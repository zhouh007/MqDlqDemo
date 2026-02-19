package com.example.mqdlq.outbox;

import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;
import org.apache.ibatis.annotations.Options;

import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface OutboxMessageMapper {

    @Insert("""
            INSERT INTO outbox_message
              (aggregate_type, aggregate_id, exchange_name, routing_key, payload, status, retry_count, next_retry_at)
            VALUES
              (#{aggregateType}, #{aggregateId}, #{exchangeName}, #{routingKey}, CAST(#{payload} AS JSON), #{status}, #{retryCount}, #{nextRetryAt})
            """)
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(OutboxMessage msg);

    @Select("""
            SELECT id, aggregate_type, aggregate_id, exchange_name, routing_key, payload, status, retry_count, last_error,
                   next_retry_at, created_at, updated_at
            FROM outbox_message
            WHERE status IN ('PENDING','FAILED')
              AND (next_retry_at IS NULL OR next_retry_at <= NOW())
            ORDER BY id ASC
            LIMIT #{limit}
            """)
    List<OutboxMessage> fetchDue(@Param("limit") int limit);

    @Update("""
            UPDATE outbox_message
            SET status = 'SENDING',
                updated_at = NOW()
            WHERE id = #{id}
              AND status IN ('PENDING','FAILED')
            """)
    int markSending(@Param("id") long id);

    @Update("""
            UPDATE outbox_message
            SET status = 'SENT',
                last_error = NULL,
                updated_at = NOW()
            WHERE id = #{id}
            """)
    int markSent(@Param("id") long id);

    @Update("""
            UPDATE outbox_message
            SET status = 'FAILED',
                retry_count = retry_count + 1,
                last_error = #{lastError},
                next_retry_at = #{nextRetryAt},
                updated_at = NOW()
            WHERE id = #{id}
            """)
    int markFailed(@Param("id") long id,
                   @Param("lastError") String lastError,
                   @Param("nextRetryAt") LocalDateTime nextRetryAt);
}

