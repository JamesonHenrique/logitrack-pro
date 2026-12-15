import { ChangeDetectorRef, Component, OnInit, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { forkJoin } from 'rxjs';
import { ApiService, DashboardSummary, MaintenanceItem, Vehicle, VehicleUtilization } from './api';

@Component({
  selector: 'app-dashboard-page',
  imports: [FormsModule, RouterLink],
  templateUrl: './dashboard.page.html',
  styleUrl: './dashboard.page.css',
})
export class DashboardPage implements OnInit {
  private readonly api = inject(ApiService);
  private readonly changeDetector = inject(ChangeDetectorRef);
  summary: DashboardSummary | null = null;
  vehicles: Vehicle[] = [];
  maintenance: MaintenanceItem[] = [];
  ranking: VehicleUtilization[] = [];
  selectedVehicle = '';
  loading = true;
  error = '';

  ngOnInit(): void {
    this.api.vehicles().subscribe({
      next: (vehicles) => {
        this.vehicles = vehicles;
        this.changeDetector.markForCheck();
      },
      error: () => {
        this.error = 'Não foi possível carregar os veículos.';
        this.changeDetector.markForCheck();
      },
    });
    this.loadDashboard();
  }

  loadDashboard(): void {
    this.loading = true;
    this.error = '';
    const vehicleId = this.selectedVehicle ? Number(this.selectedVehicle) : undefined;
    forkJoin({
      summary: this.api.summary(vehicleId),
      maintenance: this.api.maintenanceSchedule(5),
      ranking: this.api.utilization(5),
    }).subscribe({
      next: (data) => {
        this.summary = data.summary;
        this.maintenance = data.maintenance;
        this.ranking = data.ranking;
        this.loading = false;
        this.changeDetector.markForCheck();
      },
      error: () => {
        this.error = 'Não foi possível consultar os indicadores. Tente novamente.';
        this.loading = false;
        this.changeDetector.markForCheck();
      },
    });
  }

  formatKm(value: number | null | undefined): string {
    return `${(value ?? 0).toLocaleString('pt-BR', { maximumFractionDigits: 2 })} km`;
  }

  formatCurrency(value: number | null | undefined): string {
    return (value ?? 0).toLocaleString('pt-BR', { style: 'currency', currency: 'BRL' });
  }

  formatDate(value: string | null | undefined): string {
    if (!value) return 'Sem previsão';
    const [year, month, day] = value.split('-').map(Number);
    return new Intl.DateTimeFormat('pt-BR', { timeZone: 'UTC' }).format(new Date(Date.UTC(year, month - 1, day)));
  }

  formatToday(): string {
    return new Intl.DateTimeFormat('pt-BR', {
      weekday: 'long', day: 'numeric', month: 'long', year: 'numeric', timeZone: 'America/Fortaleza',
    }).format(new Date());
  }

  monthLabel(month: string | undefined): string {
    if (!month) return 'mês atual';
    const [year, monthNumber] = month.split('-').map(Number);
    const date = new Date(Date.UTC(year, monthNumber - 1, 1));
    return new Intl.DateTimeFormat('pt-BR', { month: 'long', year: 'numeric', timeZone: 'UTC' }).format(date);
  }

  barWidth(value: number, max: number): number {
    if (max <= 0) return 0;
    return Math.max(4, Math.round((value / max) * 100));
  }

  get maxKilometers(): number {
    return Math.max(0, ...this.ranking.map((vehicle) => vehicle.totalKm));
  }

  categoryCount(type: 'LEVE' | 'PESADO'): number {
    return this.summary?.volumeByCategory.find((category) => category.type === type)?.tripCount ?? 0;
  }

  get totalCategoryTrips(): number {
    return this.categoryCount('LEVE') + this.categoryCount('PESADO');
  }

  categoryGradient(): string {
    if (this.totalCategoryTrips === 0) return 'conic-gradient(#e9eef6 0 100%)';
    const lightShare = (this.categoryCount('LEVE') / this.totalCategoryTrips) * 100;
    return 'conic-gradient(#334682 0 ' + lightShare + '%, #75bdf1 ' + lightShare + '% 100%)';
  }

  categoryDescription(): string {
    return this.categoryCount('LEVE') + ' viagens de veículos leves e '
      + this.categoryCount('PESADO') + ' viagens de veículos pesados.';
  }
}
