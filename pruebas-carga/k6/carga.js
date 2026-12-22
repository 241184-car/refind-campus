import { UMBRALES, ESTADISTICAS, consultarAleatoria, pensar, construirResumen, textoResumen } from './comun.js';

const duracion = __ENV.DURACION || '30s';

export const options = {
  vus: Number(__ENV.VUS || 10),
  duration: duracion,
  thresholds: UMBRALES,
  summaryTrendStats: ESTADISTICAS,
};

export default function () {
  consultarAleatoria();
  pensar();
}

export function handleSummary(data) {
  const resumen = construirResumen(data, {
    escenario: 'carga',
    vus: Number(__ENV.VUS || 10),
    duracion_configurada: duracion,
  });
  const archivo = __ENV.SALIDA || `resultados/carga-${resumen.vus}vu.json`;
  return {
    stdout: textoResumen(resumen),
    [archivo]: JSON.stringify(resumen, null, 2) + '\n',
  };
}
