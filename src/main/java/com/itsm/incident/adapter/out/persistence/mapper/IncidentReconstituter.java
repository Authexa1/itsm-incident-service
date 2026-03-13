package com.itsm.incident.adapter.out.persistence.mapper;

import com.itsm.incident.adapter.out.persistence.entity.IncidentEntity;
import com.itsm.incident.domain.model.Incident;

import java.lang.reflect.Field;

/**
 * Reconstitutes Incident domain object from a database entity.
 * Uses reflection to set private fields, bypassing the factory validation
 * since the data is already validated and persisted.
 */
public final class IncidentReconstituter {

    private IncidentReconstituter() {}

    public static Incident from(IncidentEntity e) {
        try {
            // Create instance without invoking constructor
            Incident incident = (Incident) sun.misc.Unsafe.class
                    .getDeclaredMethod("allocateInstance", Class.class)
                    .invoke(getUnsafe(), Incident.class);

            setField(incident, "incidentId",    e.getIncidentId());
            setField(incident, "tenantId",      e.getTenantId());
            setField(incident, "title",         e.getTitle());
            setField(incident, "description",   e.getDescription());
            setField(incident, "status",        e.getStatus());
            setField(incident, "priority",      e.getPriority());
            setField(incident, "category",      e.getCategory());
            setField(incident, "reportedBy",    e.getReportedBy());
            setField(incident, "assignedTo",    e.getAssignedTo());
            setField(incident, "assignedGroup", e.getAssignedGroup());
            setField(incident, "affectedCiId",  e.getAffectedCiId());
            setField(incident, "slaId",         e.getSlaId());
            setField(incident, "createdAt",     e.getCreatedAt());
            setField(incident, "updatedAt",     e.getUpdatedAt());
            setField(incident, "resolvedAt",    e.getResolvedAt());
            setField(incident, "closedAt",      e.getClosedAt());
            setField(incident, "slaBreachAt",   e.getSlaBreachAt());
            setField(incident, "resolutionNote",e.getResolutionNote());
            setField(incident, "reopenCount",   e.getReopenCount());

            // Initialize domainEvents list
            setField(incident, "domainEvents",  new java.util.ArrayList<>());

            return incident;
        } catch (Exception ex) {
            throw new RuntimeException("Failed to reconstitute Incident from entity", ex);
        }
    }

    private static void setField(Object target, String fieldName, Object value) throws Exception {
        Field field = Incident.class.getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(target, value);
    }

    private static sun.misc.Unsafe getUnsafe() throws Exception {
        Field f = sun.misc.Unsafe.class.getDeclaredField("theUnsafe");
        f.setAccessible(true);
        return (sun.misc.Unsafe) f.get(null);
    }
}
