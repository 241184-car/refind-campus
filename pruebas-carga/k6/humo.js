import { UMBRALES, ESTADISTICAS, consultarAleatoria, pensar, construirResumen, textoResumen } from './comun.js';

const duracion = __ENV.DURACION || '20s';

export const options = {
  vus: Number(__ENV.VUS || 1),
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
    escenario: 'humo',
    vus: Number(__ENV.VUS || 1),
    duracion_configurada: duracion,
  });
  const archivo = __ENV.SALIDA || 'resultados/humo.json';
  return {
    stdout: textoResumen(resumen),
    [archivo]: JSON.stringify(resumen, null, 2) + '\n',
  };
}
