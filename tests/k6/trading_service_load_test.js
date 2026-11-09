import http from 'k6/http';
import { check, group, sleep } from 'k6';
import { Rate, Trend } from 'k6/metrics';

export const errorRate = new Rate('trading_error_rate');
export const healthTrend = new Trend('trading_health_duration');
export const walletsTrend = new Trend('trading_wallets_duration');

export const options = {
  stages: [
    { duration: '10s', target: 20 },  // Ramp-up to 20 VUs
    { duration: '20s', target: 50 },  // Sustained load at 50 VUs
    { duration: '10s', target: 0 },   // Ramp-down
  ],
  thresholds: {
    'http_req_failed': ['rate<0.01'],         // Error rate < 1%
    'http_req_duration': ['p(95)<300', 'p(99)<600'], // 95% < 300ms, 99% < 600ms
    'checks': ['rate>0.99'],                  // 99%+ checks pass
    'trading_error_rate': ['rate<0.01'],
  },
};

const TRADING_URL = 'http://127.0.0.1:3001/api/v1';

export default function () {
  const params = {
    headers: {
      'Content-Type': 'application/json',
      'Accept': 'application/json',
    },
  };

  group('01_Trading_Health', function () {
    const res = http.get(`${TRADING_URL}/health`, params);
    healthTrend.add(res.timings.duration);
    const pass = check(res, {
      'health status is 200': (r) => r.status === 200,
      'service is astra-trading-service': (r) => {
        try {
          return JSON.parse(r.body).service === 'astra-trading-service';
        } catch (_) {
          return false;
        }
      },
    });
    errorRate.add(!pass);
  });

  group('02_Smart_Money_Wallets', function () {
    const res = http.get(`${TRADING_URL}/smart-money/wallets`, params);
    walletsTrend.add(res.timings.duration);
    const pass = check(res, {
      'wallets status is 200': (r) => r.status === 200,
      'wallets is an array': (r) => {
        try {
          return Array.isArray(JSON.parse(r.body));
        } catch (_) {
          return false;
        }
      },
    });
    errorRate.add(!pass);
  });

  group('03_Smart_Money_Activity', function () {
    const res = http.get(`${TRADING_URL}/smart-money/activity?limit=10`, params);
    check(res, {
      'activity status is 200': (r) => r.status === 200,
      'activity is an array': (r) => {
        try {
          return Array.isArray(JSON.parse(r.body));
        } catch (_) {
          return false;
        }
      },
    });
  });

  sleep(0.1);
}

