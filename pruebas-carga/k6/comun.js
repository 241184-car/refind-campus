import http from 'k6/http';
import { check, sleep } from 'k6';

// URL publica por defecto. Se puede cambiar con -e BASE_URL=http://localhost:8080
export const BASE_URL = (__ENV.BASE_URL || 'https://refind-campus.chilecentral.cloudapp.azure.com').replace(/\/$/, '');

// Tiempo de pensar (think time) promedio en segundos entre peticiones de un mismo usuario virtual.
export const THINK_TIME = Number(__ENV.THINK_TIME || 1);

// Solo lecturas publicas: no se modifican datos de produccion durante las pruebas de carga.
export const RUTAS = [
  { nombre: 'listar_objetos', ruta: '/api/objetos' },
  { nombre: 'listar_categorias', ruta: '/api/categorias' },
  { nombre: 'objetos_por_tipo', ruta: '/api/objetos?tipo=ENCONTRADO' },
  { nombre: 'objetos_por_texto', ruta: '/api/objetos?q=Samsung' },
  { nombre: 'objetos_paginados', ruta: '/api/objetos/buscar?page=0&size=5' },
  { nombre: 'detalle_objeto', ruta: '/api/objetos/1' },
];

export const UMBRALES = {
  // Menos del 1 % de peticiones fallidas.
  http_req_failed: ['rate<0.01'],
  // Tiempo de respuesta de hasta 3 segundos (p95 y maximo).
  http_req_duration: ['p(95)<3000', 'max<3000'],
  // Al menos el 99 % de las comprobaciones de status/contenido deben pasar.
  checks: ['rate>0.99'],
};

export const ESTADISTICAS = ['avg', 'min', 'med', 'p(90)', 'p(95)', 'p(99)', 'max'];

export function consultarAleatoria() {
  const item = RUTAS[Math.floor(Math.random() * RUTAS.length)];
  const res = http.get(`${BASE_URL}${item.ruta}`, {
    tags: { endpoint: item.nombre },
    headers: { Accept: 'application/json' },
  });

  const contentType = res.headers['Content-Type'] || res.headers['content-type'] || '';
  check(res, {
    'status 200': (r) => r.status === 200,
    'content-type application/json': () => contentType.toLowerCase().includes('application/json'),
    'cuerpo JSON valido': (r) => {
      if (r.status !== 200 || !r.body) return false;
      try {
        return r.json() !== null;
      } catch (e) {
        return false;
      }
    },
  });

  return res;
}

export function pensar() {
  // Variacion entre 50 % y 150 % del think time configurado.
  const segundos = THINK_TIME * (0.5 + Math.random());
  if (segundos > 0) {
    sleep(segundos);
  }
}

export function salidaResumen(defecto) {
  return __ENV.SALIDA || defecto;
}

export function construirResumen(data, extra) {
  const m = data.metrics;
  const duracionMs = data.state && data.state.testRunDurationMs ? data.state.testRunDurationMs : 0;
  const peticiones = m.http_reqs ? m.http_reqs.values.count : 0;
  const fallidas = m.http_req_failed ? m.http_req_failed.values.rate : null;
  const duracion = m.http_req_duration ? m.http_req_duration.values : {};
  const checks = m.checks ? m.checks.values : {};
  const iteraciones = m.iterations ? m.iterations.values.count : null;

  return {
    ...extra,
    base_url: BASE_URL,
    think_time_s: THINK_TIME,
    duracion_total_s: Number((duracionMs / 1000).toFixed(2)),
    peticiones_http: peticiones,
    peticiones_por_s: duracionMs > 0 ? Number((peticiones / (duracionMs / 1000)).toFixed(2)) : null,
    iteraciones,
    tasa_error_http: fallidas,
    checks_rate: checks.rate !== undefined ? checks.rate : null,
    checks_passes: checks.passes !== undefined ? checks.passes : null,
    checks_fails: checks.fails !== undefined ? checks.fails : null,
    latencia_ms: {
      avg: duracion.avg,
      min: duracion.min,
      med: duracion.med,
      p90: duracion['p(90)'],
      p95: duracion['p(95)'],
      p99: duracion['p(99)'],
      max: duracion.max,
    },
    umbrales_ok: Object.fromEntries(
      Object.entries(m)
        .filter(([, valor]) => valor && valor.thresholds)
        .map(([nombre, valor]) => [
          nombre,
          Object.fromEntries(Object.entries(valor.thresholds).map(([regla, resultado]) => [regla, !!resultado.ok])),
        ])
    ),
  };
}

export function textoResumen(resumen) {
  const l = resumen.latencia_ms;
  const lineas = [
    `Escenario: ${resumen.escenario}`,
    `VUs: ${resumen.vus} | Duracion configurada: ${resumen.duracion_configurada || 'N/A'}`,
    `Peticiones HTTP: ${resumen.peticiones_http} (${resumen.peticiones_por_s} req/s) | Duracion real: ${resumen.duracion_total_s} s`,
    `Tasa de error HTTP: ${resumen.tasa_error_http !== null ? (resumen.tasa_error_http * 100).toFixed(2) + ' %' : 'N/A'}`,
    `Latencia (ms): avg=${fmt(l.avg)} min=${fmt(l.min)} med=${fmt(l.med)} p90=${fmt(l.p90)} p95=${fmt(l.p95)} p99=${fmt(l.p99)} max=${fmt(l.max)}`,
    `Checks: ${resumen.checks_rate !== null ? (resumen.checks_rate * 100).toFixed(2) + ' %' : 'N/A'} (fallos: ${resumen.checks_fails})`,
    `Umbrales: ${JSON.stringify(resumen.umbrales_ok)}`,
    '',
  ];
  return lineas.join('\n');
}

function fmt(valor) {
  return typeof valor === 'number' ? valor.toFixed(1) : 'N/A';
}
