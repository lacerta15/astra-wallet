import http from 'k6/http';
import { check, group, sleep } from 'k6';
import { Rate, Trend } from 'k6/metrics';

// Custom metrics
export const errorRate = new Rate('custom_error_rate');
export const healthLatency = new Trend('health_latency_ms');
export const tradingStatusLatency = new Trend('trading_status_latency_ms');

export const options = {
  stages: [
    { duration: '8s', target: 20 },   // Ramp-up to 20 VUs
    { duration: '20s', target: 35 },  // Sustained load at 35 VUs
    { duration: '8s', target: 0 },    // Ramp-down to 0 VUs
  ],
  thresholds: {
    // SLA Pass/Fail Criteria:
    'http_req_failed': ['rate<0.01'],          // Error rate must be under 1%
    'http_req_duration': ['p(95)<800', 'p(99)<1500'], // 95% < 800ms, 99% < 1500ms
    'checks': ['rate>0.99'],                   // 99%+ of checks must pass
    'custom_error_rate': ['rate<0.01'],
  },
};

const BASE_URL = 'http://127.0.0.1:8000/api/v1';

export default function () {
  const params = {
    headers: {
      'Content-Type': 'application/json',
      'Accept': 'application/json',
    },
  };

  group('01_System_Health', function () {
    const res = http.get(`${BASE_URL}/health`, params);
    healthLatency.add(res.timings.duration);
    const pass = check(res, {
      'health status is 200': (r) => r.status === 200,
      'health service is astra-backend': (r) => {
        try {
          return JSON.parse(r.body).service === 'astra-backend';
        } catch (_) {
          return false;
        }
      },
    });
    errorRate.add(!pass);
  });

  group('02_AI_Agent_Discovery', function () {
    const resProviders = http.get(`${BASE_URL}/agent/providers`, params);
    check(resProviders, {
      'providers status is 200': (r) => r.status === 200,
      'providers has mock or gemini': (r) => r.body.includes('mock') || r.body.includes('gemini'),
    });

    const resSkills = http.get(`${BASE_URL}/agent/skills`, params);
    check(resSkills, {
      'skills status is 200': (r) => r.status === 200,
      'skills count >= 6': (r) => {
        try {
          const data = JSON.parse(r.body);
          return (Array.isArray(data) ? data.length : (data.skills?.length || 0)) >= 6;
        } catch (_) {
          return false;
        }
      },
    });
  });

  group('03_Trading_InterService_Status', function () {
    const res = http.get(`${BASE_URL}/trading/status`, params);
    tradingStatusLatency.add(res.timings.duration);
    const pass = check(res, {
      'trading status is 200': (r) => r.status === 200,
      'trading service responded': (r) => {
        try {
          const json = JSON.parse(r.body);
          return json.service === 'astra-trading-service';
        } catch (_) {
          return false;
        }
      },
    });
    errorRate.add(!pass);
  });

  group('04_Smart_Money_Tracking', function () {
    const res = http.get(`${BASE_URL}/smart-money/wallets`, params);
    check(res, {
      'smart money wallets is 200': (r) => r.status === 200,
    });
  });

  group('05_Audit_Chain_Verification', function () {
    const res = http.get(`${BASE_URL}/audit/verify`, params);
    check(res, {
      'audit verify is 200': (r) => r.status === 200,
      'audit chain valid is true': (r) => {
        try {
          return JSON.parse(r.body).valid === true;
        } catch (_) {
          return false;
        }
      },
    });
  });

  sleep(0.1);
}
