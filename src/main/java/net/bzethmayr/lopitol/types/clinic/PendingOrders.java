package net.bzethmayr.lopitol.types.clinic;

import net.bzethmayr.lopitol.capabilities.adaptability.Adaptable;
import net.bzethmayr.lopitol.declarations.Citation;
import net.bzethmayr.lopitol.types.laboratory.DiagnosticImaging;
import net.bzethmayr.lopitol.types.laboratory.LaboratoryWork;
import net.bzethmayr.lopitol.types.pharmacy.Medication;

public interface PendingOrders extends Adaptable<PendingOrders> {
    @Citation("45 CFR 170.315(a)(1)")
    OrderEditor<Medication> getMedications();
    @Citation("45 CFR 170.315(a)(2)")
    OrderEditor<LaboratoryWork> getLaboratoryWork();
    @Citation("45 CFR 170.315(a)(3)")
    OrderEditor<DiagnosticImaging> getDiagnosticImaging();
}
