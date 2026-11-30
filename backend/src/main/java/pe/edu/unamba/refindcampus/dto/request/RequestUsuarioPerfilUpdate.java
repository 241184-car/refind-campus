package pe.edu.unamba.refindcampus.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class RequestUsuarioPerfilUpdate {

	@NotBlank(message = "El nombre es obligatorio")
	@Size(max = 120, message = "El nombre no debe superar 120 caracteres")
	private String nombre;

	@NotBlank(message = "El apellido es obligatorio")
	@Size(max = 120, message = "El apellido no debe superar 120 caracteres")
	private String apellido;

	@NotBlank(message = "El email es obligatorio")
	@Email(message = "El email no es valido")
	@Size(max = 150, message = "El email no debe superar 150 caracteres")
	private String email;

	@Size(max = 20, message = "El telefono no debe superar 20 caracteres")
	private String telefono;

	// getters/setters
	public String getNombre() { return nombre; }
	public void setNombre(String nombre) { this.nombre = nombre; }
	public String getApellido() { return apellido; }
	public void setApellido(String apellido) { this.apellido = apellido; }
	public String getEmail() { return email; }
	public void setEmail(String email) { this.email = email; }
	public String getTelefono() { return telefono; }
	public void setTelefono(String telefono) { this.telefono = telefono; }
}
