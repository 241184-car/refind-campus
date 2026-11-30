package pe.edu.unamba.refindcampus.dto.request;

import java.time.LocalDateTime;

import jakarta.validation.constraints.Size;

import pe.edu.unamba.refindcampus.staticdata.EnumEstadoObjeto;
import pe.edu.unamba.refindcampus.staticdata.EnumTipoObjeto;

public class RequestObjetoPatch {

	@Size(min = 1, max = 150, message = "El titulo debe tener entre 1 y 150 caracteres")
	private String titulo;

	private String descripcion;

	private EnumTipoObjeto tipo;

	private Long categoriaId;

	private Long usuarioId;

	private LocalDateTime fechaEvento;

	@Size(min = 1, max = 200, message = "El lugar debe tener entre 1 y 200 caracteres")
	private String lugar;

	private EnumEstadoObjeto estado;

	@Size(max = 500, message = "La URL de imagen no debe superar 500 caracteres")
	private String imagenUrl;

	// getters/setters
	public String getTitulo() { return titulo; }
	public void setTitulo(String titulo) { this.titulo = titulo; }
	public String getDescripcion() { return descripcion; }
	public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
	public EnumTipoObjeto getTipo() { return tipo; }
	public void setTipo(EnumTipoObjeto tipo) { this.tipo = tipo; }
	public Long getCategoriaId() { return categoriaId; }
	public void setCategoriaId(Long categoriaId) { this.categoriaId = categoriaId; }
	public Long getUsuarioId() { return usuarioId; }
	public void setUsuarioId(Long usuarioId) { this.usuarioId = usuarioId; }
	public LocalDateTime getFechaEvento() { return fechaEvento; }
	public void setFechaEvento(LocalDateTime fechaEvento) { this.fechaEvento = fechaEvento; }
	public String getLugar() { return lugar; }
	public void setLugar(String lugar) { this.lugar = lugar; }
	public EnumEstadoObjeto getEstado() { return estado; }
	public void setEstado(EnumEstadoObjeto estado) { this.estado = estado; }
	public String getImagenUrl() { return imagenUrl; }
	public void setImagenUrl(String imagenUrl) { this.imagenUrl = imagenUrl; }
}
