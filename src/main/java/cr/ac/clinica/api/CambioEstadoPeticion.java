package cr.ac.clinica.api;

import cr.ac.clinica.model.EstadoCita;
import jakarta.validation.constraints.NotNull;

public record CambioEstadoPeticion(@NotNull EstadoCita estado) { }
