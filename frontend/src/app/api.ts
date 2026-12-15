import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

export interface Vehicle {
  id: number;
  placa: string;
  modelo: string;
  tipo: 'LEVE' | 'PESADO';
  ano: number | null;
}

export interface Trip {
  id: number;
  veiculo: Vehicle;
  dataSaida: string;
  dataChegada: string | null;
  origem: string | null;
  destino: string | null;
  kmPercorrida: number | null;
}

export interface TripInput {
  veiculoId: number;
  dataSaida: string;
  dataChegada: string;
  origem: string;
  destino: string;
  kmPercorrida: number;
}

export interface Page<T> {
  items: T[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
}

export interface DashboardSummary {
  totalKm: number;
  completedTripCount: number;
  volumeByCategory: { type: string; tripCount: number }[];
  mostUsedVehicle: { vehicleId: number; plate: string; model: string; type: string; totalKm: number } | null;
  estimatedMaintenanceCost: number;
  month: string;
}

export interface MaintenanceItem {
  id: number;
  plate: string;
  model: string;
  service: string | null;
  startDate: string;
  expectedEndDate: string | null;
  estimatedCost: number | null;
  status: 'PENDENTE' | 'EM_REALIZACAO' | 'CONCLUIDA';
}

export interface VehicleUtilization {
  vehicleId: number;
  plate: string;
  model: string;
  type: string;
  totalKm: number;
}

export interface TripFilters {
  page: number;
  size: number;
  sort: string;
  search?: string;
  vehicleId?: number;
  from?: string;
  to?: string;
}

@Injectable({ providedIn: 'root' })
export class ApiService {
  private readonly http = inject(HttpClient);
  private readonly base = '/api/v1';

  summary(vehicleId?: number): Observable<DashboardSummary> {
    let params = new HttpParams();
    if (vehicleId !== undefined) params = params.set('vehicleId', vehicleId);
    return this.http.get<DashboardSummary>(`${this.base}/dashboard/summary`, { params });
  }

  maintenanceSchedule(limit = 5): Observable<MaintenanceItem[]> {
    return this.http.get<MaintenanceItem[]>(`${this.base}/dashboard/maintenance-schedule`, {
      params: { limit },
    });
  }

  utilization(limit = 5): Observable<VehicleUtilization[]> {
    return this.http.get<VehicleUtilization[]>(`${this.base}/dashboard/vehicle-utilization`, {
      params: { limit },
    });
  }

  vehicles(): Observable<Vehicle[]> {
    return this.http.get<Vehicle[]>(`${this.base}/vehicles`);
  }

  trips(filters: TripFilters): Observable<Page<Trip>> {
    let params = new HttpParams()
      .set('page', filters.page)
      .set('size', filters.size)
      .set('sort', filters.sort);
    if (filters.search) params = params.set('search', filters.search);
    if (filters.vehicleId !== undefined) params = params.set('vehicleId', filters.vehicleId);
    if (filters.from) params = params.set('from', filters.from);
    if (filters.to) params = params.set('to', filters.to);
    return this.http.get<Page<Trip>>(`${this.base}/trips`, { params });
  }

  trip(id: number): Observable<Trip> {
    return this.http.get<Trip>(`${this.base}/trips/${id}`);
  }

  createTrip(input: TripInput): Observable<Trip> {
    return this.http.post<Trip>(`${this.base}/trips`, input);
  }

  updateTrip(id: number, input: TripInput): Observable<Trip> {
    return this.http.put<Trip>(`${this.base}/trips/${id}`, input);
  }

  deleteTrip(id: number): Observable<void> {
    return this.http.delete<void>(`${this.base}/trips/${id}`);
  }
}
