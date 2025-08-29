package net.bzethmayr.lopitol.types.clinic;

import net.bzethmayr.lopitol.capabilities.adaptability.registry.AdapterRegistry;
import net.bzethmayr.lopitol.capabilities.adaptability.extension.ParameterizedAdaptable;
import net.bzethmayr.lopitol.capabilities.adaptability.annotation.RegistersAdaptations;
import net.bzethmayr.lopitol.types.Patient;
import net.bzethmayr.lopitol.types.laboratory.DiagnosticImaging;
import net.bzethmayr.lopitol.types.laboratory.LaboratoryWork;
import net.bzethmayr.lopitol.types.meta.TypeToken;
import net.bzethmayr.lopitol.types.meta.TypeToken.TypeReference;
import net.bzethmayr.lopitol.types.pharmacy.Medication;

public interface OrderEditor<O> extends ParameterizedAdaptable<O, OrderEditor<O>> {

    @RegistersAdaptations
    static void registerPatientEditors(final AdapterRegistry<?> registry) {
        final TypeToken<OrderEditor<Medication>> editsMedications = new TypeReference<>() {};
        final TypeToken<OrderEditor<LaboratoryWork>> editsLabWork = new TypeReference<>() {};
        final TypeToken<OrderEditor<DiagnosticImaging>> editsImaging = new TypeReference<>() {};

        registry.registerAdaptation(Patient.class, editsMedications, p -> new BasicOrderEditor<>(
                editsMedications, null));
        registry.registerAdaptation(Patient.class, editsLabWork, p -> new BasicOrderEditor<>(
                editsLabWork, null));
        registry.registerAdaptation(Patient.class, editsImaging, p -> new BasicOrderEditor<>(
                editsImaging, null));
    }
}
