package com.itsm.incident.domain.model;

public enum Priority {
    P1,  // Critical  — response: 15 min, resolution: 4 hrs
    P2,  // High      — response: 30 min, resolution: 8 hrs
    P3,  // Medium    — response: 2 hrs,  resolution: 24 hrs
    P4,  // Low       — response: 4 hrs,  resolution: 48 hrs
    P5   // Planning  — response: 8 hrs,  resolution: 72 hrs
}
