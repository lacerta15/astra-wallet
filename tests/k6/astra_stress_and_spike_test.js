import http from 'k6/http';
import { check, group, sleep } from 'k6';
import { Rate, Trend } from 'k6/metrics';

export const spikeErrorRate = new Rate('spike_error_rate');
export const endToEndLatency = new Trend('e2e_trading_latency');

export const options = {
  stages: [
    { duration: '5s', target: 10 },   // Warm-up
    { duration: '10s', target: 100 },  // Extreme Traffic Spike to 100 concurrent VUs!
    { duration: '20s', target: 100 },  // Sustained Heavy Stress
    { duration: '10s', target: 0 },    // Cool-down & Recovery
  ],
  thresholds: {
    // Under heavy stress of 100 concurrent users:
    'http_req_failed': ['rate<0.02'],          // Max 2% error rate under peak stress
    'http_req_duration': ['p(95)<350', 'p(99)<700'], // 95% < 350ms, 99% < 700ms
    'checks': ['rate>0.98'],                   // 98%+ checks must pass
    'spike_error_rate': ['rate<0.02'],
  },
};

const FASTAPI_URL = 'http://127.0.0.1:8000/api/v1';
const TRADING_URL = 'http://127.0.0.1:3001/api/v1';

export default function () {
  const params = {
    headers: {
      'Content-Type': 'application/json',
      'Accept': 'application/json',
    },
  };

  // 1. Inter-service query (FastAPI -> Trading Service)
  group('Spike_FastAPI_Trading_Status', function () {
    const res = http.get(`${FASTAPI_URL}/trading/status`, params);
    endToEndLatency.add(res.timings.duration);
    const pass = check(res, {
      'status 200': (r) => r.status === 200,
      'has trading service name': (r) => r.body.includes('astra-trading-service'),
    });
    spikeErrorRate.add(!pass);
  });

  // 2. High-frequency Health checks
  group('Spike_FastAPI_Health', function () {
    const res = http.get(`${FASTAPI_URL}/health`, params);
    const pass = check(res, {
      'status 200': (r) => r.status === 200,
    });
    spikeErrorRate.add(!pass);
  });

  // 3. Direct Trading Service Load
  group('Spike_Trading_Direct_Health', function () {
    const res = http.get(`${TRADING_URL}/health`, params);
    const pass = check(res, {
      'status 200': (r) => r.status === 200,
    });
    spikeErrorRate.add(!pass);
  });

  // 4. Smart Money concurrent queries
  group('Spike_FastAPI_Smart_Money', function () {
    const res = http.get(`${FASTAPI_URL}/smart-money/wallets`, params);
    const pass = check(res, {
      'status 200': (r) => r.status === 200,
    });
    spikeErrorRate.add(!pass);
  });

  sleep(0.05); // Rapid concurrent hammering
}

