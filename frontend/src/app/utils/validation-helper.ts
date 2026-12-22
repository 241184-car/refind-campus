/**
 * Helper de validaciones nulas tipadas para reducir duplicación en services.
 * Patrones S2259 "Avoid empty string literals as default values".
 * 
 * Uso en services:
 *   import { validarTexto, validarEntero, validarEstado, validarRol } from './utils/validation-helper';
 *   return { campo: validarTexto(dto.campo, 'default') };
 */

export function validarTexto(valor: string | null | undefined, defaultValue: string = ''): string {
  return valor != null ? valor : defaultValue;
}

export function validarEntero(valor: number | null | undefined, defaultValue: number = 0): number {
  return valor != null ? valor : defaultValue;
}

export function validarEnum<T extends string>(
  valor: string | null | undefined,
  enumValues: T[],
  defaultValue: T
): T {
  return (valor != null && enumValues.includes(valor as T)) ? (valor as T) : defaultValue;
}

export function validarRol(valor: string | null | undefined): 'ESTUDIANTE' | 'ADMIN' {
  return validarEnum(valor, ['ESTUDIANTE', 'ADMIN'], 'ESTUDIANTE');
}

export function validarEstado(
  valor: string | null | undefined,
  opciones: ('ACTIVO' | 'INACTIVO' | 'SUSPENDIDO' | 'REGISTRADO' | 'CERRADO' | 'RECLAMADO' | 'PENDIENTE' | 'APROBADA' | 'RECHAZADA')[],
  defaultValue: string
): string {
  return validarEnum(valor, opciones, defaultValue);
}