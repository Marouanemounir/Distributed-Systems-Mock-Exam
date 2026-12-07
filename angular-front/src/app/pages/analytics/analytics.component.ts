import { AfterViewInit, Component, ElementRef, inject, OnDestroy, signal, ViewChild } from '@angular/core';
import { DatePipe, DecimalPipe } from '@angular/common';
import { Subscription } from 'rxjs';
import { Chart, registerables } from 'chart.js';
import { AnalyticsService } from '../../services/analytics.service';
import { OrderStats } from '../../models/models';

Chart.register(...registerables);

@Component({
  selector: 'app-analytics',
  imports: [DecimalPipe, DatePipe],
  templateUrl: './analytics.component.html'
})
export class AnalyticsComponent implements AfterViewInit, OnDestroy {
  @ViewChild('chart') canvas!: ElementRef<HTMLCanvasElement>;
  private analyticsService = inject(AnalyticsService);
  private subscription?: Subscription;
  private chart?: Chart;

  current = signal<OrderStats>({ count: 0, total: 0, windowStart: 0, windowEnd: 0 });
  connected = signal(false);

  ngAfterViewInit(): void {
    this.chart = new Chart(this.canvas.nativeElement, {
      type: 'line',
      data: {
        labels: [],
        datasets: [
          { label: 'Nombre de commandes (5 s)', data: [], borderColor: '#0d6efd', backgroundColor: 'rgba(13,110,253,.15)', fill: true, tension: .3, yAxisID: 'y' },
          { label: 'Total des commandes (MAD, 5 s)', data: [], borderColor: '#198754', tension: .3, yAxisID: 'y1' }
        ]
      },
      options: {
        animation: false,
        responsive: true,
        maintainAspectRatio: false,
        scales: {
          x: { ticks: { maxRotation: 0, autoSkip: true, maxTicksLimit: 12 } },
          y: { beginAtZero: true, title: { display: true, text: 'Nombre' } },
          y1: { beginAtZero: true, position: 'right', grid: { drawOnChartArea: false }, title: { display: true, text: 'MAD' } }
        }
      }
    });

    this.subscription = this.analyticsService.stream().subscribe(stats => {
      this.connected.set(true);
      this.current.set(stats);
      const chart = this.chart!;
      chart.data.labels!.push(new Date().toLocaleTimeString());
      chart.data.datasets[0].data.push(stats.count);
      chart.data.datasets[1].data.push(stats.total);
      if (chart.data.labels!.length > 60) {
        chart.data.labels!.shift();
        chart.data.datasets.forEach(d => d.data.shift());
      }
      chart.update();
    });
  }

  ngOnDestroy(): void {
    this.subscription?.unsubscribe();
    this.chart?.destroy();
  }
}
