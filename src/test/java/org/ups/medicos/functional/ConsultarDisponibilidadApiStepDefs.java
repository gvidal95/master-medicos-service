package org.ups.medicos.functional;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.cucumber.java.es.Cuando;
import io.cucumber.java.es.Dado;
import io.cucumber.java.es.Entonces;
import io.cucumber.java.es.Y;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.ups.medicos.application.port.out.TurnoRepositoryPort;
import org.ups.medicos.domain.agenda.EstadoTurno;
import org.ups.medicos.domain.agenda.Turno;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.LocalDate;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

import static org.assertj.core.api.Assertions.assertThat;

public class ConsultarDisponibilidadApiStepDefs {

    @LocalServerPort
    private int puerto;

    @Autowired
    private TurnoRepositoryPort turnoRepositoryPort;

    private final HttpClient httpClient = HttpClient.newHttpClient();
    private final ObjectMapper objectMapper = new ObjectMapper();

    private int codigoRespuesta;
    private JsonNode cuerpoRespuesta;
    private final BlockingQueue<String> lineasEvento = new LinkedBlockingQueue<>();
    private final BlockingQueue<String> lineasEventoSegundaRecepcionista = new LinkedBlockingQueue<>();

    private String baseUrl() {
        return "http://localhost:" + puerto + "/api/v1";
    }

    private void ejecutarGet(String path) throws Exception {
        HttpRequest request = HttpRequest.newBuilder(URI.create(baseUrl() + path)).GET().build();
        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        codigoRespuesta = response.statusCode();
        cuerpoRespuesta = response.body().isBlank() ? null : objectMapper.readTree(response.body());
    }

    @Cuando("la recepcionista consulta GET \\/medicos\\/med-1\\/disponibilidad para hoy")
    public void consultaDisponibilidadMedico1() throws Exception {
        ejecutarGet("/medicos/med-1/disponibilidad?fecha=" + LocalDate.now());
    }

    @Cuando("la recepcionista consulta GET \\/medicos\\/no-existe\\/disponibilidad para hoy")
    public void consultaDisponibilidadMedicoInexistente() throws Exception {
        ejecutarGet("/medicos/no-existe/disponibilidad?fecha=" + LocalDate.now());
    }

    @Cuando("la recepcionista consulta GET \\/medicos\\/med-1\\/disponibilidad para una fecha pasada")
    public void consultaDisponibilidadMedico1FechaPasada() throws Exception {
        ejecutarGet("/medicos/med-1/disponibilidad?fecha=" + LocalDate.now().minusDays(30));
    }

    @Cuando("la recepcionista consulta GET \\/medicos\\/med-2\\/disponibilidad para una fecha futura sin turnos")
    public void consultaDisponibilidadMedico2FechaFuturaSinTurnos() throws Exception {
        ejecutarGet("/medicos/med-2/disponibilidad?fecha=" + LocalDate.now().plusDays(365));
    }

    @Entonces("la API responde {int}")
    public void laApiResponde(int codigo) {
        assertThat(codigoRespuesta).isEqualTo(codigo);
    }

    @Y("el cuerpo de la respuesta incluye el turno {string} en estado {string}")
    public void elCuerpoDeLaRespuestaIncluyeElTurnoEnEstado(String turnoId, String estado) {
        boolean encontrado = StreamSupport.stream(cuerpoRespuesta.get("turnos").spliterator(), false)
            .anyMatch(t -> t.get("id").asText().equals(turnoId) && t.get("estado").asText().equals(estado));
        assertThat(encontrado).as("turno %s en estado %s en %s", turnoId, estado, cuerpoRespuesta).isTrue();
    }

    @Y("el turno {string} de la respuesta indica el consultorio {string}")
    public void elTurnoDeLaRespuestaIndicaElConsultorio(String turnoId, String consultorioId) {
        boolean encontrado = StreamSupport.stream(cuerpoRespuesta.get("turnos").spliterator(), false)
            .anyMatch(t -> t.get("id").asText().equals(turnoId)
                && t.hasNonNull("consultorio")
                && t.get("consultorio").get("id").asText().equals(consultorioId));
        assertThat(encontrado).as("turno %s con consultorio %s en %s", turnoId, consultorioId, cuerpoRespuesta).isTrue();
    }

    @Y("el cuerpo de la respuesta no incluye ningún turno")
    public void elCuerpoDeLaRespuestaNoIncluyeNingunTurno() {
        assertThat(cuerpoRespuesta.get("turnos")).isEmpty();
    }

    @Dado("que la recepcionista está suscrita a GET \\/medicos\\/med-1\\/disponibilidad\\/eventos para hoy")
    public void suscritaAEventos() throws InterruptedException {
        suscribir(lineasEvento);
        // Se espera a que el sondeo de cambios capture el estado base antes de provocar el cambio
        Thread.sleep(2500);
    }

    @Dado("que dos recepcionistas están suscritas simultáneamente a GET \\/medicos\\/med-1\\/disponibilidad\\/eventos para hoy")
    public void dosRecepcionistasSuscritasSimultaneamente() throws InterruptedException {
        suscribir(lineasEvento);
        suscribir(lineasEventoSegundaRecepcionista);
        // Se espera a que el sondeo de cambios capture el estado base antes de provocar el cambio
        Thread.sleep(2500);
    }

    private void suscribir(BlockingQueue<String> destino) {
        String url = baseUrl() + "/medicos/med-1/disponibilidad/eventos?fecha=" + LocalDate.now();
        HttpRequest request = HttpRequest.newBuilder(URI.create(url)).GET().build();
        Thread lector = new Thread(() -> {
            try {
                HttpResponse<Stream<String>> response = httpClient.send(request, HttpResponse.BodyHandlers.ofLines());
                response.body().forEach(destino::offer);
            } catch (Exception ignored) {
                // el hilo termina cuando se cierra la conexión al final del escenario
            }
        });
        lector.setDaemon(true);
        lector.start();
    }

    @Cuando("el turno {string} cambia a estado {string} en la base de datos")
    public void elTurnoCambiaDeEstadoEnLaBaseDeDatos(String turnoId, String estado) {
        Turno turno = turnoRepositoryPort.buscarPorId(turnoId).orElseThrow();
        if (EstadoTurno.valueOf(estado) == EstadoTurno.DISPONIBLE) {
            turno.liberar();
        } else {
            turno.ocupar();
        }
        turnoRepositoryPort.guardar(turno);
    }

    @Entonces("el canal de eventos emite en menos de 5 segundos un evento del turno {string} con estado {string}")
    public void elCanalDeEventosEmiteEnMenosDeCincoSegundos(String turnoId, String estado) throws InterruptedException {
        esperarEvento(lineasEvento, turnoId, estado);
    }

    @Entonces("ambas recepcionistas reciben en menos de 5 segundos un evento del turno {string} con estado {string}")
    public void ambasRecepcionistasRecibenElEvento(String turnoId, String estado) throws InterruptedException {
        esperarEvento(lineasEvento, turnoId, estado);
        esperarEvento(lineasEventoSegundaRecepcionista, turnoId, estado);
    }

    private void esperarEvento(BlockingQueue<String> cola, String turnoId, String estado) throws InterruptedException {
        long limite = System.currentTimeMillis() + 5000;
        StringBuilder recibido = new StringBuilder();
        boolean encontrado = false;
        while (System.currentTimeMillis() < limite) {
            String linea = cola.poll(500, TimeUnit.MILLISECONDS);
            if (linea != null) {
                recibido.append(linea).append('\n');
                if (recibido.toString().contains(turnoId) && recibido.toString().contains(estado)) {
                    encontrado = true;
                    break;
                }
            }
        }
        assertThat(encontrado)
            .as("Se esperaba un evento SSE del turno %s en estado %s dentro de 5s. Recibido: %s", turnoId, estado, recibido)
            .isTrue();
    }
}
