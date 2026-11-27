document.addEventListener('DOMContentLoaded', () => {
    if (typeof Chart === 'undefined') {
        return;
    }

    document.querySelectorAll('canvas[data-chart-type]').forEach(canvas => {
        const container = document.querySelector(`[data-chart-values="${canvas.id}"]`);
        const points = Array.from(container?.querySelectorAll('[data-label]') ?? []);
        if (points.length === 0) {
            const fallback = document.createElement('p');
            fallback.className = 'empty-state small mb-0';
            fallback.textContent = 'Недостаточно данных для построения диаграммы';
            canvas.replaceWith(fallback);
            return;
        }

        const isCurrency = canvas.id === 'revenue-chart';
        new Chart(canvas, {
            type: canvas.dataset.chartType,
            data: {
                labels: points.map(point => point.dataset.label),
                datasets: [{
                    label: isCurrency ? 'Выручка, ₽' : 'Количество единиц',
                    data: points.map(point => Number(point.dataset.value)),
                    backgroundColor: ['#18181B', '#D95D24', '#64748B', '#F59E0B'],
                    borderRadius: canvas.dataset.chartType === 'bar' ? 8 : 0
                }]
            },
            options: {
                responsive: true,
                maintainAspectRatio: false,
                plugins: {
                    legend: {
                        display: canvas.dataset.chartType === 'doughnut',
                        position: 'bottom'
                    }
                },
                scales: canvas.dataset.chartType === 'bar' ? {
                    y: { beginAtZero: true, ticks: { precision: 0 } },
                    x: { grid: { display: false } }
                } : undefined
            }
        });
    });
});
