import http from 'k6/http';
import { check, sleep } from 'k6';
import { uuidv4 } from 'https://jslib.k6.io/k6-utils/1.4.0/index.js';
import { Trend, Rate } from 'k6/metrics'; // Import Trend and Rate for custom metrics

// Configuration parameters
const BASE_URL = 'http://localhost:8080';
const TOTAL_DELIVERIES = 50_000; // Increased to 100,000 deliveries for setup

// Custom metrics
const processBatchDuration = new Trend('process_batch_duration', true);
const processBatchSuccessRate = new Rate('process_batch_success_rate');
const chunkProcessingDuration = new Trend('chunk_processing_duration', true);
const chunkSuccessRate = new Rate('chunk_success_rate');

// New custom metric for Prometheus scrape
const prometheusScrapeDuration = new Trend('prometheus_scrape_duration', true);
const prometheusScrapeSuccessRate = new Rate('prometheus_scrape_success_rate');

export const options = {
    scenarios: {
        // Phase 1: Creation is handled in setup() to easily collect IDs.
        // This phase is for data preparation, not for measuring load.
        // Metrics from setup() are not included in the main test results.

        // Phase 2: Ramping Load for Batch Processing (Main Load Test)
        process_batch_ramping: {
            executor: 'ramping-vus',
            startVUs: 0, // Start with 0 VUs
            stages: [
                { duration: '1m', target: 50 },  // Ramp up to 50 VUs over 1 minute
                { duration: '2m', target: 100 }, // Ramp up to 100 VUs over the next 2 minutes
                { duration: '3m', target: 100 }, // Stay at 100 VUs for 3 minutes (Sustained Load)
                { duration: '1m', target: 0 },   // Ramp down to 0 VUs over 1 minute
            ],
            gracefulRampDown: '30s', // Give VUs 30s to finish current iterations
            exec: 'processBatch',     // Function to execute for this scenario
            startTime: '0s',          // Start immediately after setup
        },

        // Scenario: Periodically scrape Prometheus metrics from the application
        prometheus_scraper: {
            executor: 'constant-vus', // Use a constant number of VUs
            vus: 1,                   // Only one VU is needed for scraping
            duration: '7m',           // Run for the duration of the main test (7 minutes)
            exec: 'scrapePrometheusMetrics', // Function to execute for this scenario
            startTime: '1s',          // Start scraping shortly after the test begins
            gracefulStop: '10s',      // Shorter graceful stop for scraper
        },
    },
    setupTimeout: '1800s', // Increased to 30 minutes for 100,000 creations
    thresholds: {
        // Global HTTP metrics
        'http_req_duration': ['p(95)<500'], // 95% of HTTP requests should be below 500ms
        'http_req_failed': ['rate<0.01'],    // HTTP request failure rate should be below 1%

        // Batch processing metrics
        'process_batch_success_rate': ['rate>0.99'], // Overall batch processing success rate
        'chunk_success_rate': ['rate>0.99'],         // Individual chunk processing success rate
        'process_batch_duration': ['p(95)<15000'], // 95% of full batch processing should be under 15s
        'chunk_processing_duration': ['p(95)<5000'], // 95% of chunk processing should be under 5s

        // Prometheus scraper metrics
        'prometheus_scrape_success_rate': ['rate>0.99'], // Prometheus scrape success rate
        'prometheus_scrape_duration': ['p(95)<200'], // Prometheus scrape should be fast
    },
};

// 1. Setup Phase: Create 100,000 deliveries and return their IDs
export function setup() {
    console.log(`[Setup] Starting creation of ${TOTAL_DELIVERIES} deliveries...`);

    let createdIds = [];
    let batchSize = 25; // Parallel requests per batch for creation

    // Base date for generating unique timestamps
    const baseDate = new Date('2025-01-01T10:00:00.000Z'); // Ensure base date has milliseconds

    for (let i = 0; i < TOTAL_DELIVERIES; i += batchSize) {
        // Add a progress log here
        if (i % (TOTAL_DELIVERIES / 10) === 0 && i !== 0) { // Log every 10% progress
            console.log(`[Setup] Progress: ${((i / TOTAL_DELIVERIES) * 100).toFixed(0)}% (${i}/${TOTAL_DELIVERIES} deliveries processed)`);
        }

        let requests = {};
        for (let j = 0; j < batchSize && (i + j) < TOTAL_DELIVERIES; j++) {
            let idx = i + j;

            // Generate unique startedAt by adding 'idx' seconds to the base date
            const uniqueStartedAtDate = new Date(baseDate.getTime() + idx); // Add idx seconds
            const startedAt = uniqueStartedAtDate.toISOString();


            // Set finishedAt 1 hour after startedAt
            const finishedAtDate = new Date(uniqueStartedAtDate.getTime() + (60 * 60 * 1000)); // Add 1 hour
            const finishedAt = finishedAtDate.toISOString();

            let payload = JSON.stringify({
                vehicleId: `k6-veh-${idx}`, // Still unique per delivery
                status: 'DELIVERED',
                address: `K6 Street ${idx}`,
                startedAt: startedAt,
                finishedAt: finishedAt
            });

            requests[idx] = {
                method: 'POST',
                url: `${BASE_URL}/deliveries`,
                body: payload,
                params: { headers: { 'Content-Type': 'application/json' } }
            };
        }

        let responses = http.batch(requests);

        for (const [key, res] of Object.entries(responses)) {
            if (res.status === 201 || res.status === 200) {
                try {
                    let body = JSON.parse(res.body);
                    if (body.id) createdIds.push(body.id);
                } catch (e) {
                    console.error(`VU ${__VU}: Failed to parse response body for request ${key}: ${res.body ? res.body.substring(0, 100) : 'No response body'}... Error: ${e}`);
                }
            } else {
                console.error(`VU ${__VU}: Failed to create delivery for request ${key}: Status ${res.status}, Body: ${res.body ? res.body.substring(0, 100) : 'No response body'}...`);
            }
        }

        // Small nap to let the logs breath if needed, or go full speed
        sleep(0.1);
    }

    console.log(`[Setup] Finished. Created ${createdIds.length} deliveries.`);
    if (createdIds.length < TOTAL_DELIVERIES) {
        console.warn(`[Setup] Warning: Only ${createdIds.length} out of ${TOTAL_DELIVERIES} deliveries were created.`);
    }
    return { ids: createdIds };
}

// 2. Action Phase: Process the batch
export function processBatch(data) {
    const startTime = Date.now();
    let overallSuccess = true;

    if (!data.ids || data.ids.length === 0) {
        console.error(`VU ${__VU}: No IDs received from setup!`);
        processBatchSuccessRate.add(false);
        return;
    }

    // Each VU will process a random chunk of IDs from the total pool
    const CHUNK_SIZE = 500;
    const numChunks = Math.ceil(data.ids.length / CHUNK_SIZE);
    const randomChunkIndex = Math.floor(Math.random() * numChunks); // Pick a random chunk to start with
    const startIdx = randomChunkIndex * CHUNK_SIZE;
    const endIdx = Math.min(startIdx + CHUNK_SIZE, data.ids.length);
    const chunkIds = data.ids.slice(startIdx, endIdx);

    let payload = JSON.stringify({ deliveryIds: chunkIds });

    // Log first chunk only to avoid log spam
    if (__VU === 1 && __ITER === 0) { // Log only for VU 1, first iteration
        console.log(`VU ${__VU}: \n=== REQUEST PAYLOAD START (First Chunk) ===\n${payload.substring(0, 500)}...\n=== REQUEST PAYLOAD END ===\n`);
    }

    let res = http.post(`${BASE_URL}/deliveries/invoice`, payload, {
        headers: { 'Content-Type': 'application/json' },
        timeout: '60s' // Generous timeout for 500 items
    });
    let chunkDuration = Date.now() - startTime; // Duration for this single chunk request

    console.log(`VU ${__VU}: Processing chunk (randomly selected from index ${randomChunkIndex}) - Status: ${res.status}, Duration: ${chunkDuration}ms`);

    const chunkCheckResult = check(res, {
        'status is 207 (Multi-Status)': (r) => r.status === 207, // Check for 207 Multi-Status
        'duration < 10s': (r) => chunkDuration < 10000, // Check if chunk processing is fast enough
        'all items in batch processed successfully': (r) => {
            if (!r.body) return false;
            try {
                const responseArray = JSON.parse(r.body);
                // Ensure it's an array and all items have status 200 and no error
                    return Array.isArray(responseArray) && responseArray.every(item => // Accept 200 OK or 201 Created
                        (item.status === 200 || item.status === 201) && item.error === null
                );
            } catch (e) {
                console.error(`VU ${__VU}: Failed to parse batch response body for check: ${e}`);
                return false;
            }
        },
    });

    chunkSuccessRate.add(chunkCheckResult);
    chunkProcessingDuration.add(chunkDuration);

    if (!chunkCheckResult) {
        overallSuccess = false;
        console.error(`VU ${__VU}: Chunk failed. Response: ${res.body ? res.body.substring(0, 200) : 'No response body'}...`);
    }

    processBatchSuccessRate.add(overallSuccess); // Add overall success for this iteration

    // Small sleep between iterations to simulate user "think time" or processing
    sleep(0.5);
}

// Function to scrape Prometheus metrics
export function scrapePrometheusMetrics() {
    const scrapeUrl = `${BASE_URL}/actuator/prometheus`;
    const startTime = Date.now();

    let res = http.get(scrapeUrl);

    let duration = Date.now() - startTime;

    const success = check(res, {
        'Prometheus scrape status is 200': (r) => r.status === 200,
        'Prometheus scrape duration < 200ms': (r) => duration < 200,
    });

    prometheusScrapeDuration.add(duration);
    prometheusScrapeSuccessRate.add(success);

    if (success) {
        console.log(`[Prometheus Scraper] VU ${__VU}: Scraped ${scrapeUrl} - Status: ${res.status}, Duration: ${duration}ms`);
        // WARNING: Logging full body here will be extremely verbose!
        // console.log(`[Prometheus Scraper] Metrics snapshot:\n${res.body.substring(0, 500)}...`);
    } else {
        console.error(`[Prometheus Scraper] VU ${__VU}: Failed to scrape ${scrapeUrl} - Status: ${res.status}, Duration: ${duration}ms, Error: ${res.error}`);
    }

    // Sleep for 2 seconds before the next scrape
    sleep(2);
}