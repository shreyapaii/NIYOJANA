package com.niyojana.engine.datamgmt.embedded;

/**
 * Category 4: Search budget metrics indicating whether execution timed out or exhausted max steps
 */
public class SearchBudgetMetrics {

    private long recursionSteps;
    private int maxDepthReached;
    private long timeoutLimitMs;
    private boolean searchBudgetExhausted;

    public SearchBudgetMetrics() {
    }

    public SearchBudgetMetrics(long recursionSteps, int maxDepthReached, long timeoutLimitMs, boolean searchBudgetExhausted) {
        this.recursionSteps = recursionSteps;
        this.maxDepthReached = maxDepthReached;
        this.timeoutLimitMs = timeoutLimitMs;
        this.searchBudgetExhausted = searchBudgetExhausted;
    }

    public long getRecursionSteps() {
        return recursionSteps;
    }

    public void setRecursionSteps(long recursionSteps) {
        this.recursionSteps = recursionSteps;
    }

    public int getMaxDepthReached() {
        return maxDepthReached;
    }

    public void setMaxDepthReached(int maxDepthReached) {
        this.maxDepthReached = maxDepthReached;
    }

    public long getTimeoutLimitMs() {
        return timeoutLimitMs;
    }

    public void setTimeoutLimitMs(long timeoutLimitMs) {
        this.timeoutLimitMs = timeoutLimitMs;
    }

    public boolean isSearchBudgetExhausted() {
        return searchBudgetExhausted;
    }

    public void setSearchBudgetExhausted(boolean searchBudgetExhausted) {
        this.searchBudgetExhausted = searchBudgetExhausted;
    }
}
