import { ESTADISTICAS, consultarAleatoria, pensar, construirResumen, textoResumen } from './comun.js';

// Escenario de estres: rampa progresiva de usuarios virtuales concurrentes.
// No se usa umbral de latencia para poder observar hasta donde aguanta el sistema;
// el reporte se construye con la latencia y los errores recolectados en cada meseta.
const escalones = __ENV.ESCALONES || '10,50,100,150,190,220';
const segundosPorEscalon = Number(__ENV.SEGUNDOS_ESCALON || 15);
const objetivoMaximo = Number(__ENV.VUS_MAX || 220);

function crearEtapas() {
  const etapas = [];
  const destinos = escalones
    .split(',')
    .map((valor) => Number(valor.trim()))
    .filter((valor) => Number.isFinite(valor) && valor > 0);

  let anterior = 0;
  for (const destino of destinos) {
    if (destino > objetivoMaximo) continue;
    etapas.push({ duration: `${segundosPorEscalon}s`, target: destino });
    anterior = destino;
  }
  etapas.push({ duration: '10s', target: 0 });
  return etapas;
}

export const options = {
  scenarios: {
    estres: {
      executor: 'ramping-vus',
      startVUs: 0,
      stages: crearEtapas(),
      gracefulRampDown: '10s',
    },
  },
  thresholds: {
    // En estres solo se exige que no haya una tasa alta de errores tecnicos.
    http_req_failed: ['rate<0.05'],
  },
  summaryTrendStats: ESTADISTICAS,
};

export default function () {
  consultarAleatoria();
  pensar();
}

export function handleSummary(data) {
  const resumen = construirResumen(data, {
    escenario: 'estres',
    vus: objetivoMaximo,
    duracion_configurada: `${crearEtapas().map((e) => `${e.duration}->${e.target}VUs`).join(', ')}`,
    escalones: escalones,
    segundos_por_escalon: segundosPorEscalon,
  });
  const archivo = __ENV.SALIDA || 'resultados/estres.json';
  return {
    stdout: textoResumen(resumen),
    [archivo]: JSON.stringify(resumen, null, 2) + '\n',
  };
}
