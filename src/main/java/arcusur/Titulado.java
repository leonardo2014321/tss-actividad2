package arcusur;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;

/**
 * Respuesta de un titulado de Ingeniería de Sistemas a la encuesta.
 * Cada objeto es una fila de la tabla {@code titulado}.
 *
 * Los campos opcionales dependen de las rutas condicionales del formulario:
 * por ejemplo, "nivelPosgrado" solo se llena si "formacion" es SI.
 *
 * Las reglas de abajo (@NotBlank, @NotNull) las exige el formulario web. Las respuestas importadas desde Excel
 * (POST /api/importar/titulados) se guardan aunque les falte alguno de esos campos: queda vacío (null), esa respuesta
 * no entra en el análisis de ese campo y el panel de calidad de datos lo cuenta como dato faltante.
 */
@Entity
@Table(name = "titulado", uniqueConstraints = @UniqueConstraint(name = "uk_titulado_propietario_email", columnNames = {"propietario", "email"}))
public class Titulado {

  /** Identificador autogenerado. */
  @Id @GeneratedValue public Long id;

  /** Usuario dueño de la fila. Lo asigna y lo filtra Hibernate (ver {@link Propietario}). */
  @org.hibernate.annotations.TenantId @com.fasterxml.jackson.annotation.JsonIgnore 
  @Column(columnDefinition = "varchar(30) default 'administrador'") public String propietario;

  /** Correo que identifica la respuesta: obligatorio y único por usuario del panel. Se guarda en minúsculas. */
  @NotBlank @Email @Size(max = 255) public String email;

  /** Fecha y hora de registro (ISO 8601). La asigna el servidor al guardar. */
  @Size(max = 40) public String registrado;

  // ---- Campos obligatorios en todas las rutas ----
  @NotBlank @Size(max = 255) public String edad, genero, formacion, interes, situacion, redContactos;

  /**
   * Trayectoria laboral. El formulario web las exige a todos, pero el servidor las acepta vacías porque las respuestas
   * importadas desde Excel pueden no tenerlas (por ejemplo, quien nunca trabajó).
   */
  @Size(max = 255) public String tiempoPrimerTrabajo, numEmpleos;

  /** Años de vida profesional y años desempleado (0 a 60). Base de media, mediana y desviación estándar. */
  @NotNull @DecimalMin("0") @DecimalMax("60") public Double aniosProfesionales, aniosDesempleado;

  /** Escalas Likert de 4 niveles: 1 = Totalmente en desacuerdo ... 4 = Totalmente de acuerdo. */
  @NotNull @Min(1) @Max(4) public Integer opinionPosgrado, satisfaccion, concordancia;

  /** Pertinencia del puesto (Likert 1 a 4). Solo la responde quien trabaja en una organización. */
  @Min(1) @Max(4) public Integer pertinencia;

  // ---- Campos condicionales (rutas del formulario) ----
  /** Formación complementaria (solo si formacion = SI). */
  @Size(max = 255) public String nivelPosgrado, dondeCurso, financiamiento, nombrePrograma;
  /** Interés en posgrado (solo si interes = SI). */
  @Size(max = 255) public String area, orgPosgrado;
  /** Datos del trabajo actual (solo si trabaja en una organización). */
  @Size(max = 255) public String empresa, rubro, sector, departamento, areaOrg, cargo, antiguedad, medio, remuneracion, primerEmpleo;
  /** Datos de contacto opcionales (el correo es obligatorio y está arriba). */
  @Size(max = 255) public String telefono, linkedin;

  /** Preguntas de elección múltiple: las opciones elegidas van separadas por "|". */
  @Size(max = 1500) @Column(length = 1500) public String utiles, mejorar, ventaja, pocoUtiles;

  /** true si el registro es de demostración (ficticio); permite borrarlo sin tocar datos reales. */
  public boolean demo;

  /** Marca la hora de registro en el servidor, sin importar lo que envíe el cliente. */
  @PrePersist
  void alGuardar() {
    registrado = java.time.OffsetDateTime.now().toString();
  }
}
