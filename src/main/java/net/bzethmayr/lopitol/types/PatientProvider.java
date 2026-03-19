package net.bzethmayr.lopitol.types;

import net.bzethmayr.lopitol.types.demographics.NamesPerson;

public interface PatientProvider extends CarePair {
    NamesPerson providerName();
}
