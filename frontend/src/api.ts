export type Station = { id: string; name: string; address: string; latitude: number; longitude: number; status: string; pricePerKwh: number; chargers: number; demoData?: boolean };
export type RoutePlan = { distanceKm: number; driveMinutes: number; energyRequiredKwh: number; arrivalSocPercent: number; estimatedCost: number; requiresCharging: boolean; dataMode: string; distanceType: string; recommendedStops: { stationName: string; distanceFromOriginKm: number; pricePerKwh: number; reason: string }[] };
const base = import.meta.env.VITE_API_URL ?? 'http://localhost:8080/api/v1';
const demoStations: Station[] = [
  { id: 'demo-1', name: 'VOLTWAY Indiranagar Hub', address: '100 Feet Road, Bengaluru', latitude: 12.9784, longitude: 77.6408, status: 'AVAILABLE', pricePerKwh: .24, chargers: 2, demoData: true },
  { id: 'demo-2', name: 'VOLTWAY Airport Express', address: 'Terminal Road, Bengaluru', latitude: 13.1986, longitude: 77.7066, status: 'LIMITED', pricePerKwh: .29, chargers: 1, demoData: true },
  { id: 'demo-3', name: 'VOLTWAY Mangaluru Coast', address: 'NH 66, Mangaluru', latitude: 12.9141, longitude: 74.856, status: 'AVAILABLE', pricePerKwh: .22, chargers: 1, demoData: true }
];
export async function getStations(): Promise<{ stations: Station[]; mode: string }> { try { const r = await fetch(`${base}/stations`); if (!r.ok) throw new Error(); return { stations: await r.json(), mode: 'BACKEND DATA' }; } catch { return { stations: demoStations, mode: 'DEMO DATA — API OFFLINE' }; } }
export async function planRoute(): Promise<RoutePlan> {
  const r = await fetch(`${base}/routes/plan`, { method: 'POST', headers: {'Content-Type':'application/json'}, body: JSON.stringify({originLat:12.9784,originLon:77.6408,destinationLat:12.9141,destinationLon:74.856,batteryKwh:60,socPercent:35,reservePercent:15,consumptionKwhPer100Km:16}) });
  if (!r.ok) throw new Error('Route service unavailable'); return r.json();
}

