package com.itsm.incident.domain.model;

import java.util.Set;

public enum IncidentStatus {

    NEW {
        @Override
        public Set<IncidentStatus> allowedTransitions() {
            return Set.of(ASSIGNED, CANCELLED);
        }
    },
    ASSIGNED {
        @Override
        public Set<IncidentStatus> allowedTransitions() {
            return Set.of(IN_PROGRESS, CANCELLED);
        }
    },
    IN_PROGRESS {
        @Override
        public Set<IncidentStatus> allowedTransitions() {
            return Set.of(PENDING, RESOLVED, CANCELLED);
        }
    },
    PENDING {
        @Override
        public Set<IncidentStatus> allowedTransitions() {
            return Set.of(IN_PROGRESS, CANCELLED);
        }
    },
    RESOLVED {
        @Override
        public Set<IncidentStatus> allowedTransitions() {
            return Set.of(CLOSED, IN_PROGRESS); // IN_PROGRESS = reopen
        }
    },
    CLOSED {
        @Override
        public Set<IncidentStatus> allowedTransitions() {
            return Set.of(IN_PROGRESS); // re-open path
        }
    },
    CANCELLED {
        @Override
        public Set<IncidentStatus> allowedTransitions() {
            return Set.of(); // terminal state
        }
    };

    public abstract Set<IncidentStatus> allowedTransitions();

    public boolean canTransitionTo(IncidentStatus target) {
        return allowedTransitions().contains(target);
    }
}
