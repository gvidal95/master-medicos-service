package org.ups.medicos.functional;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.cucumber.java.es.Cuando;
import io.cucumber.java.es.Entonces;
import io.cucumber.java.es.Y;
import org.springframework.boot.test.web.server.LocalServerPort;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.stream.StreamSupport;

import static org.assertj.core.api.Assertions.assertThat;

public class ListarMedicosApiStepDefs {

    @LocalServerPort
    private int puerto;

    private final HttpClient httpClient = HttpClient.newHttpClient();
    private final ObjectMapper objectMapper = new ObjectMapper();

    private int codigoRespuesta;
    private JsonNode cuerpoRespuesta;

    private String baseUrl() {
        return "http://localhost:" + puerto + "/api/v1";
    }

    private void ejecutarGet(String path) throws Exception {
        HttpRequest request = HttpRequest.newBuilder(URI.create(baseUrl() + path)).GET().build();
        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        codigoRespuesta = response.statusCode();
        cuerpoRespuesta = response.body().isBlank() ? null : objectMapper.readTree(response.body());
    }

    @Cuando("la recepcionista consulta GET \\/especialidades")
    public void consultaEspecialidades() throws Exception {
        ejecutarGet("/especialidades");
    }

    @Cuando("la recepcionista consulta GET \\/medicos filtrando por la especialidad {string}")
    public void consultaMedicosFiltrando(String especialidadId) throws Exception {
        ejecutarGet("/medicos?especialidadId=" + especialidadId);
    }

    @Entonces("la API de especialidades responde {int}")
    public void laApiDeEspecialidadesResponde(int codigo) {
        assertThat(codigoRespuesta).isEqualTo(codigo);
    }

    @Y("el cuerpo incluye la especialidad {string}")
    public void elCuerpoIncluyeLaEspecialidad(String nombre) {
        boolean encontrado = StreamSupport.stream(cuerpoRespuesta.spliterator(), false)
            .anyMatch(e -> e.get("nombre").asText().equals(nombre));
        assertThat(encontrado).isTrue();
    }

    @Y("el cuerpo de médicos incluye al médico {string}")
    public void elCuerpoDeMedicosIncluyeAlMedico(String medicoId) {
        assertThat(contieneMedico(medicoId)).isTrue();
    }

    @Y("el cuerpo de médicos no incluye al médico {string}")
    public void elCuerpoDeMedicosNoIncluyeAlMedico(String medicoId) {
        assertThat(contieneMedico(medicoId)).isFalse();
    }

    private boolean contieneMedico(String medicoId) {
        return StreamSupport.stream(cuerpoRespuesta.spliterator(), false)
            .anyMatch(m -> m.get("id").asText().equals(medicoId));
    }
}
