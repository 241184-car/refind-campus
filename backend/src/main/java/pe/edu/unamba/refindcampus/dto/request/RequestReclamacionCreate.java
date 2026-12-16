package pe.edu.unamba.refindcampus.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class RequestReclamacionCreate {

	@NotNull(message = "El objeto es obligatorio")
	private Long objetoId;

	@NotNull(message = "El usuario es obligatorio")
	@Schema(description = "Campo de compatibilidad del contrato. El servidor lo sustituye por el usuario asociado al JWT.")
	private Long usuarioId;

	@NotBlank(message = "El mensaje es obligatorio")
	@Size(max = 2000, message = "El mensaje no debe superar 2000 caracteres")
	private String mensaje;

	// getters/setters
	public Long getObjetoId() { return objetoId; }
	public void setObjetoId(Long objetoId) { this.objetoId = objetoId; }
	public Long getUsuarioId() { return usuarioId; }
	public void setUsuarioId(Long usuarioId) { this.usuarioId = usuarioId; }
	public String getMensaje() { return mensaje; }
	public void setMensaje(String mensaje) { this.mensaje = mensaje; }
}
