export type Station = { id: string; name: string; address: string; latitude: number; longitude: number; status: string; pricePerKwh: number; chargers: number; demoData?: boolean };
export type RoutePlan = { distanceKm: number; driveMinutes: number; energyRequiredKwh: number; arrivalSocPercent: number; estimatedCost: number; requiresCharging: boolean; dataMode: string; distanceType: string; recommendedStops: { stationName: string; distanceFromOriginKm: number; pricePerKwh: number; reason: string }[] };
export type Vehicle = { id:string; manufacturer:string; model:string; nickname:string|null; registrationLabel:string|null; modelYear:number; batteryCapacityKwh:number; maxChargingPowerKw:number; maxAcChargingPowerKw:number; maxDcChargingPowerKw:number; currentBatteryPercent:number; connectorType:string; estimatedRangeKm:number; consumptionKwhPer100km:number; demonstrationSpecification:boolean; favourite:boolean };
export type VehicleInput = Omit<Vehicle,'id'|'demonstrationSpecification'|'ownerEmail'>;
export type TokenPair={accessToken:string;refreshToken:string;tokenType:'Bearer';expiresIn:number;email:string;role:string};
const base = import.meta.env.VITE_API_URL ?? 'http://localhost:8080/api/v1';
const demoStations: Station[] = [
  { id: 'demo-1', name: 'VOLTWAY Indiranagar Hub', address: '100 Feet Road, Bengaluru', latitude: 12.9784, longitude: 77.6408, status: 'AVAILABLE', pricePerKwh: .24, chargers: 2, demoData: true },
  { id: 'demo-2', name: 'VOLTWAY Airport Express', address: 'Terminal Road, Bengaluru', latitude: 13.1986, longitude: 77.7066, status: 'LIMITED', pricePerKwh: .29, chargers: 1, demoData: true },
  { id: 'demo-3', name: 'VOLTWAY Mangaluru Coast', address: 'NH 66, Mangaluru', latitude: 12.9141, longitude: 74.856, status: 'AVAILABLE', pricePerKwh: .22, chargers: 1, demoData: true }
];
export async function getStations(): Promise<{ stations: Station[]; mode: string }> { try { const r = await fetch(`${base}/stations`); if (!r.ok) throw new Error(); return { stations: await r.json(), mode: 'BACKEND DATA' }; } catch { return { stations: demoStations, mode: 'DEMO DATA — API OFFLINE' }; } }
export async function planRoute(options:{originLat:number;originLon:number;destinationLat:number;destinationLon:number;batteryKwh:number;socPercent:number;reservePercent:number;consumptionKwhPer100Km:number}): Promise<RoutePlan> {
  const r = await fetch(`${base}/routes/plan`, { method: 'POST', headers: {'Content-Type':'application/json'}, body: JSON.stringify(options) });
  if (!r.ok) throw new Error('Route service unavailable'); return r.json();
}
async function vehicleRequest(path:string,auth:string,method='GET',body?:unknown){const response=await fetch(`${base}/vehicles${path}`,{method,headers:{Authorization:auth,'Content-Type':'application/json'},...(body?{body:JSON.stringify(body)}:{})});if(!response.ok)throw new Error(response.status===401?'Login failed. Check your account details.':response.status===403?'This account cannot access that vehicle.':`Vehicle request failed (${response.status}).`);return response.status===204?null:response.json();}
export async function authenticate(email:string,password:string,register=false):Promise<TokenPair>{const response=await fetch(`${base}/auth/${register?'register':'login'}`,{method:'POST',headers:{'Content-Type':'application/json'},body:JSON.stringify({email,password})});if(!response.ok)throw new Error(response.status===409?'An account with this email may already exist.':`Authentication failed (${response.status}).`);return response.json();}
export async function endSession(refreshToken:string){await fetch(`${base}/auth/logout`,{method:'POST',headers:{'Content-Type':'application/json'},body:JSON.stringify({refreshToken})});}
export async function getVehicles(auth:string):Promise<Vehicle[]>{return vehicleRequest('',auth);}
export async function saveVehicle(auth:string,input:VehicleInput,id?:string):Promise<Vehicle>{return vehicleRequest(id?`/${id}`:'',auth,id?'PUT':'POST',input);}
export async function deleteVehicle(auth:string,id:string):Promise<void>{await vehicleRequest(`/${id}`,auth,'DELETE');}

