package com.niyojana.engine.datamgmt.embedded;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Frozen, immutable collection of active confirmed constraints used by Engine 3 and Engine 1
 */
public class ConstraintSnapshot {

    private Instant snapshotTimestamp;
    private int totalRulesCount;
    private List<ConstraintSnapshotItem> items = new ArrayList<>();

    public ConstraintSnapshot() {
        this.snapshotTimestamp = Instant.now();
    }

    public ConstraintSnapshot(Instant snapshotTimestamp, List<ConstraintSnapshotItem> items) {
        this.snapshotTimestamp = snapshotTimestamp != null ? snapshotTimestamp : Instant.now();
        this.items = items != null ? new ArrayList<>(items) : new ArrayList<>();
        this.totalRulesCount = this.items.size();
    }

    public Instant getSnapshotTimestamp() {
        return snapshotTimestamp;
    }

    public void setSnapshotTimestamp(Instant snapshotTimestamp) {
        this.snapshotTimestamp = snapshotTimestamp;
    }

    public int getTotalRulesCount() {
        return totalRulesCount;
    }

    public void setTotalRulesCount(int totalRulesCount) {
        this.totalRulesCount = totalRulesCount;
    }

    public List<ConstraintSnapshotItem> getItems() {
        return Collections.unmodifiableList(items);
    }

    public void setItems(List<ConstraintSnapshotItem> items) {
        this.items = items != null ? new ArrayList<>(items) : new ArrayList<>();
        this.totalRulesCount = this.items.size();
    }
}
