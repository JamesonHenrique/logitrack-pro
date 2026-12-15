import { ChangeDetectorRef, Component, OnInit, inject } from '@angular/core';
import { FormsModule, ReactiveFormsModule, FormBuilder, Validators } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';
import { ApiService, Page, Trip, TripInput, Vehicle } from './api';

@Component({
  selector: 'app-trips-page',
  imports: [FormsModule, ReactiveFormsModule],
  templateUrl: './trips.page.html',
  styleUrl: './trips.page.css',
})
export class TripsPage implements OnInit {
  private readonly api = inject(ApiService);
  private readonly changeDetector = inject(ChangeDetectorRef);
  private readonly formBuilder = inject(FormBuilder).nonNullable;
  private readonly route = inject(ActivatedRoute);

  vehicles: Vehicle[] = [];
  result: Page<Trip> | null = null;
  trips: Trip[] = [];
  loading = true;
  error = '';
  success = '';
  search = '';
  vehicleId = '';
  from = '';
  to = '';
  page = 0;
  readonly size = 10;
  sort = 'data_saida,desc';
  editor: 'create' | 'edit' | null = null;
  editingId: number | null = null;
  viewing: Trip | null = null;
  deleteTarget: Trip | null = null;
  deleting = false;
  saving = false;
  dateError = '';
  serverErrors: Record<string, string> = {};

  readonly form = this.formBuilder.group({
    veiculoId: ['', Validators.required],
    dataSaida: ['', Validators.required],
    dataChegada: ['', Validators.required],
    origem: ['', [Validators.required, Validators.maxLength(100)]],
    destino: ['', [Validators.required, Validators.maxLength(100)]],
    kmPercorrida: [0, [Validators.required, Validators.min(0), Validators.max(9999999.99)]],
  });

  ngOnInit(): void {
    this.api.vehicles().subscribe({
      next: (vehicles) => {
        this.vehicles = vehicles;
        this.changeDetector.markForCheck();
      },
      error: () => {
        this.error = 'Não foi possível carregar a lista de veículos.';
        this.changeDetector.markForCheck();
      },
    });
    this.loadTrips();
    this.route.queryParamMap.subscribe((params) => {
      if (params.get('create') === 'true') this.newTrip();
    });
  }

  loadTrips(): void {
    this.loading = true;
    this.error = '';
    this.api.trips({
      page: this.page,
      size: this.size,
      sort: this.sort,
      search: this.search.trim() || undefined,
      vehicleId: this.vehicleId ? Number(this.vehicleId) : undefined,
      from: this.from || undefined,
      to: this.to || undefined,
    }).subscribe({
      next: (result) => {
        this.result = result;
        this.trips = result.items;
        this.loading = false;
        this.changeDetector.markForCheck();
      },
      error: () => {
        this.error = 'Não foi possível consultar as viagens. Confira a conexão com a API.';
        this.loading = false;
        this.changeDetector.markForCheck();
      },
    });
  }

  applyFilters(): void {
    this.page = 0;
    this.loadTrips();
  }

  changeSort(): void {
    this.sort = this.sort === 'data_saida,desc' ? 'data_saida,asc' : 'data_saida,desc';
    this.page = 0;
    this.loadTrips();
  }

  previousPage(): void {
    if (this.page > 0) {
      this.page--;
      this.loadTrips();
    }
  }

  nextPage(): void {
    if (this.result && this.page + 1 < this.result.totalPages) {
      this.page++;
      this.loadTrips();
    }
  }

  newTrip(): void {
    this.editor = 'create';
    this.editingId = null;
    this.viewing = null;
    this.dateError = '';
    this.serverErrors = {};
    this.form.reset({ veiculoId: '', dataSaida: '', dataChegada: '', origem: '', destino: '', kmPercorrida: 0 });
  }

  editTrip(trip: Trip): void {
    this.api.trip(trip.id).subscribe({
      next: (item) => {
        this.editor = 'edit';
        this.editingId = item.id;
        this.viewing = null;
        this.dateError = '';
        this.serverErrors = {};
        this.form.reset({
          veiculoId: String(item.veiculo.id),
          dataSaida: item.dataSaida?.slice(0, 16) ?? '',
          dataChegada: item.dataChegada?.slice(0, 16) ?? '',
          origem: item.origem ?? '',
          destino: item.destino ?? '',
          kmPercorrida: item.kmPercorrida ?? 0,
        });
        this.changeDetector.markForCheck();
      },
      error: () => {
        this.error = 'Não foi possível abrir esta viagem para edição.';
        this.changeDetector.markForCheck();
      },
    });
  }

  viewTrip(trip: Trip): void {
    this.editor = null;
    this.api.trip(trip.id).subscribe({
      next: (item) => {
        this.viewing = item;
        this.changeDetector.markForCheck();
      },
      error: () => {
        this.error = 'Não foi possível consultar esta viagem.';
        this.changeDetector.markForCheck();
      },
    });
  }

  closeEditor(): void {
    this.editor = null;
    this.viewing = null;
    this.dateError = '';
    this.serverErrors = {};
  }

  saveTrip(): void {
    this.success = '';
    this.serverErrors = {};
    this.dateError = '';
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    const value = this.form.getRawValue();
    if (value.dataChegada < value.dataSaida) {
      this.dateError = 'A chegada deve ocorrer na mesma data ou depois da saída.';
      return;
    }
    const input: TripInput = {
      veiculoId: Number(value.veiculoId),
      dataSaida: value.dataSaida,
      dataChegada: value.dataChegada,
      origem: value.origem.trim(),
      destino: value.destino.trim(),
      kmPercorrida: Number(value.kmPercorrida),
    };
    this.saving = true;
    const request = this.editor === 'edit' && this.editingId !== null
      ? this.api.updateTrip(this.editingId, input)
      : this.api.createTrip(input);
    request.subscribe({
      next: () => {
        this.success = this.editor === 'edit' ? 'Viagem atualizada.' : 'Viagem cadastrada.';
        this.saving = false;
        this.closeEditor();
        this.page = 0;
        this.loadTrips();
        this.changeDetector.markForCheck();
      },
      error: (error: { error?: { detail?: string; errors?: Record<string, string> } }) => {
        this.serverErrors = error.error?.errors ?? {};
        this.error = error.error?.detail ?? 'Não foi possível salvar a viagem. Revise os campos e tente novamente.';
        this.saving = false;
        this.changeDetector.markForCheck();
      },
    });
  }

  deleteTrip(trip: Trip): void {
    this.deleteTarget = trip;
    this.error = '';
  }

  cancelDelete(): void {
    if (this.deleting) return;
    this.deleteTarget = null;
  }

  confirmDelete(): void {
    const trip = this.deleteTarget;
    if (!trip || this.deleting) return;
    this.error = '';
    this.success = '';
    this.deleting = true;
    this.api.deleteTrip(trip.id).subscribe({
      next: () => {
        this.success = 'Viagem excluída.';
        this.deleteTarget = null;
        this.deleting = false;
        if (this.trips.length === 1 && this.page > 0) this.page--;
        this.loadTrips();
        this.changeDetector.markForCheck();
      },
      error: () => {
        this.error = 'Não foi possível excluir esta viagem.';
        this.deleting = false;
        this.changeDetector.markForCheck();
      },
    });
  }

  formatDateTime(value: string | null): string {
    if (!value) return '—';
    const [date, time = ''] = value.split('T');
    const [year, month, day] = date.split('-');
    return `${day}/${month}/${year}${time ? ` · ${time.slice(0, 5)}` : ''}`;
  }

  formatKm(value: number | null): string {
    return `${(value ?? 0).toLocaleString('pt-BR', { maximumFractionDigits: 2 })} km`;
  }

  fieldInvalid(field: string): boolean {
    const control = this.form.get(field);
    return !!control && control.invalid && (control.touched || control.dirty);
  }
}
