package pe.edu.unamba.refindcampus.dto.request;

import java.time.LocalDateTime;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import pe.edu.unamba.refindcampus.staticdata.EnumEstadoObjeto;
import pe.edu.unamba.refindcampus.staticdata.EnumTipoObjeto;

public class RequestObjetoCreate {

	@NotBlank(message = "El titulo es obligatorio")
	@Size(max = 150, message = "El titulo no debe superar 150 caracteres")
	private String titulo;

	@NotBlank(message = "La descripcion es obligatoria")
	private String descripcion;

	@NotNull(message = "El tipo es obligatorio")
	private EnumTipoObjeto tipo;

	@NotNull(message = "La categoria es obligatoria")
	private Long categoriaId;

	@NotNull(message = "El usuario es obligatorio")
	private Long usuarioId;

	@NotNull(message = "La fecha del evento es obligatoria")
	private LocalDateTime fechaEvento;

	@NotBlank(message = "El lugar es obligatorio")
	@Size(max = 200, message = "El lugar no debe superar 200 caracteres")
	private String lugar;

	private EnumEstadoObjeto estado;

	@Size(max = 500, message = "La URL de imagen no debe superar 500 caracteres")
	private String imagenUrl;

	public String getTitulo() {
		return titulo;
	}

	public void setTitulo(String titulo) {
		this.titulo = titulo;
	}

	public String getDescripcion() {
		return descripcion;
	}

	public void setDescripcion(String descripcion) {
		this.descripcion = descripcion;
	}

	public EnumTipoObjeto getTipo() {
		return tipo;
	}

	public void setTipo(EnumTipoObjeto tipo) {
		this.tipo = tipo;
	}

	public Long getCategoriaId() {
		return categoriaId;
	}

	public void setCategoriaId(Long categoriaId) {
		this.categoriaId = categoriaId;
	}

	public Long getUsuarioId() {
		return usuarioId;
	}

	public void setUsuarioId(Long usuarioId) {
		this.usuarioId = usuarioId;
	}

	public LocalDateTime getFechaEvento() {
		return fechaEvento;
	}

	public void setFechaEvento(LocalDateTime fechaEvento) {
		this.fechaEvento = fechaEvento;
	}

	public String getLugar() {
		return lugar;
	}

	public void setLugar(String lugar) {
		this.lugar = lugar;
	}

	public EnumEstadoObjeto getEstado() {
		return estado;
	}

	public void setEstado(EnumEstadoObjeto estado) {
		this.estado = estado;
	}

	public String getImagenUrl() {
		return imagenUrl;
	}

	public void setImagenUrl(String imagenUrl) {
		this.imagenUrl = imagenUrl;
	}
}
