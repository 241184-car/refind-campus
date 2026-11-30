package pe.edu.unamba.refindcampus.dto.request;

import jakarta.validation.constraints.Size;

public class RequestCategoriaPatch {

	@Size(min = 1, max = 80, message = "El nombre debe tener entre 1 y 80 caracteres")
	private String nombre;

	@Size(max = 255, message = "La descripcion no debe superar 255 caracteres")
	private String descripcion;

	private Boolean activo;

	public String getNombre() {
		return nombre;
	}

	public void setNombre(String nombre) {
		this.nombre = nombre;
	}

	public String getDescripcion() {
		return descripcion;
	}

	public void setDescripcion(String descripcion) {
		this.descripcion = descripcion;
	}

	public Boolean getActivo() {
		return activo;
	}

	public void setActivo(Boolean activo) {
		this.activo = activo;
	}
}
