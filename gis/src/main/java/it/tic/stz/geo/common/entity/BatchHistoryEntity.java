package it.tic.stz.geo.common.entity;

import it.tic.stz.geo.common.aspect.BatchHistoryType;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Entity
@Table(name = "tb_batch_history", schema = "public")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class BatchHistoryEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "history_id")
    private Long historyId;

    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false, length = 20)
    private BatchHistoryType type;

    @Column(name = "history_name", nullable = false, columnDefinition = "text")
    private String historyName;

    @Column(name = "method_signature", nullable = false, columnDefinition = "text")
    private String methodSignature;

    @Column(name = "target_table", columnDefinition = "text")
    private String targetTable;

    @Column(name = "status", nullable = false, length = 30)
    private String status;

    @Column(name = "returned_at", nullable = false)
    private Instant returnedAt;

    public BatchHistoryEntity(BatchHistoryType type, String historyName, String methodSignature, String targetTable, Instant returnedAt) {
        this.type = type;
        this.historyName = historyName;
        this.methodSignature = methodSignature;
        this.targetTable = targetTable;
        this.status = "RETURNED";
        this.returnedAt = returnedAt;
    }
}
