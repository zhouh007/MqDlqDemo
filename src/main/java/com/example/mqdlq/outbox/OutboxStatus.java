package com.example.mqdlq.outbox;

public enum OutboxStatus {
    PENDING,
    SENDING,
    SENT,
    FAILED
}

