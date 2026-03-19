package net.bzethmayr.lopitol.types;

import net.bzethmayr.lopitol.capabilities.adaptability.Adaptable;
import net.bzethmayr.lopitol.capabilities.adaptability.annotation.Adapts;
import net.bzethmayr.lopitol.types.demographics.NamesPerson;

public interface Patient extends Adaptable<Patient> {
    NamesPerson patientName();

    @Adapts
    static String patientName(final Patient patient) {
        return patient.patientName().fullName();
    }
}
