/**
 * Дневник путешествий - Main JavaScript
 */

// Функция для определения геолокации пользователя
function getCurrentLocation() {
    if (!navigator.geolocation) {
        alert('Геолокация не поддерживается вашим браузером');
        return;
    }

    // Показываем индикатор загрузки
    const locationBtn = event.target;
    const originalText = locationBtn.textContent;
    locationBtn.textContent = 'Определение местоположения...';
    locationBtn.disabled = true;

    navigator.geolocation.getCurrentPosition(
        function(position) {
            // Успешно получили координаты
            document.getElementById('latitude').value = position.coords.latitude.toFixed(6);
            document.getElementById('longitude').value = position.coords.longitude.toFixed(6);

            // Опционально: получаем название местоположения через reverse geocoding
            reverseGeocode(position.coords.latitude, position.coords.longitude);

            // Восстанавливаем кнопку
            locationBtn.textContent = originalText;
            locationBtn.disabled = false;

            // Визуальная обратная связь
            flashElement(document.getElementById('latitude'), '#d4edda');
            flashElement(document.getElementById('longitude'), '#d4edda');
        },
        function(error) {
            // Ошибка при получении координат
            let errorMessage = 'Не удалось определить местоположение: ';
            switch(error.code) {
                case error.PERMISSION_DENIED:
                    errorMessage += 'доступ запрещен пользователем';
                    break;
                case error.POSITION_UNAVAILABLE:
                    errorMessage += 'информация о местоположении недоступна';
                    break;
                case error.TIMEOUT:
                    errorMessage += 'время ожидания истекло';
                    break;
                default:
                    errorMessage += 'неизвестная ошибка';
            }

            alert(errorMessage);
            locationBtn.textContent = originalText;
            locationBtn.disabled = false;
        },
        {
            enableHighAccuracy: true,
            timeout: 10000,
            maximumAge: 0
        }
    );
}

// Функция для обратного геокодирования (координаты -> адрес)
function reverseGeocode(lat, lon) {
    fetch(`https://nominatim.openstreetmap.org/reverse?format=json&lat=${lat}&lon=${lon}`)
        .then(response => response.json())
        .then(data => {
            if (data && data.display_name) {
                const locationField = document.getElementById('location');
                // Заполняем поле местоположения, если оно пустое
                if (!locationField.value || locationField.value.trim() === '') {
                    locationField.value = data.display_name;
                    flashElement(locationField, '#d4edda');
                }
            }
        })
        .catch(error => {
            console.log('Reverse geocoding failed:', error);
        });
}

// Функция для визуальной обратной связи (подсветка элемента)
function flashElement(element, color) {
    const originalBg = element.style.backgroundColor;
    element.style.backgroundColor = color;
    element.style.transition = 'background-color 0.5s';

    setTimeout(() => {
        element.style.backgroundColor = originalBg;
    }, 1500);
}

// Функция для предпросмотра изображения
function previewImage(url) {
    const previewContainer = document.getElementById('image-preview');
    if (previewContainer && url) {
        previewContainer.innerHTML = `<img src="${url}" alt="Предпросмотр" style="max-width: 300px; max-height: 200px;">`;
    }
}

// Валидация формы перед отправкой
document.addEventListener('DOMContentLoaded', function() {
    const travelForm = document.querySelector('.travel-form');

    if (travelForm) {
        travelForm.addEventListener('submit', function(e) {
            const title = document.getElementById('title');
            const location = document.getElementById('location');
            const startDate = document.getElementById('startDate');
            const endDate = document.getElementById('endDate');

            let errors = [];

            // Проверка обязательных полей
            if (!title || !title.value.trim()) {
                errors.push('Название путешествия обязательно для заполнения');
            }

            if (!location || !location.value.trim()) {
                errors.push('Местоположение обязательно для заполнения');
            }

            // Проверка дат
            if (startDate && endDate && startDate.value && endDate.value) {
                const start = new Date(startDate.value);
                const end = new Date(endDate.value);

                if (end < start) {
                    errors.push('Дата окончания не может быть раньше даты начала');
                }
            }

            // Проверка координат
            const lat = document.getElementById('latitude');
            const lon = document.getElementById('longitude');

            if (lat && lat.value) {
                const latValue = parseFloat(lat.value);
                if (latValue < -90 || latValue > 90) {
                    errors.push('Широта должна быть в диапазоне от -90 до 90');
                }
            }

            if (lon && lon.value) {
                const lonValue = parseFloat(lon.value);
                if (lonValue < -180 || lonValue > 180) {
                    errors.push('Долгота должна быть в диапазоне от -180 до 180');
                }
            }

            // Проверка рейтинга
            const rating = document.getElementById('rating');
            if (rating && rating.value) {
                const ratingValue = parseFloat(rating.value);
                if (ratingValue < 1 || ratingValue > 5) {
                    errors.push('Оценка должна быть в диапазоне от 1 до 5');
                }
            }

            // Показываем ошибки
            if (errors.length > 0) {
                e.preventDefault();
                alert('Пожалуйста, исправьте следующие ошибки:\n\n' + errors.join('\n'));
            }
        });

        // Предпросмотр изображения при вводе URL
        const imageUrlInput = document.getElementById('imageUrl');
        if (imageUrlInput) {
            imageUrlInput.addEventListener('blur', function() {
                previewImage(this.value);
            });
        }
    }

    // Автоматическое скрытие алертов
    const alerts = document.querySelectorAll('.alert');
    alerts.forEach(alert => {
        setTimeout(() => {
            alert.style.transition = 'opacity 0.5s';
            alert.style.opacity = '0';
            setTimeout(() => {
                if (alert.parentNode) {
                    alert.parentNode.removeChild(alert);
                }
            }, 500);
        }, 5000);
    });
});

// Функция для форматирования стоимости
function formatCost(cost) {
    return new Intl.NumberFormat('ru-RU', {
        style: 'currency',
        currency: 'RUB',
        minimumFractionDigits: 2
    }).format(cost);
}

// Функция для расчета продолжительности путешествия
function calculateDuration(startDate, endDate) {
    const start = new Date(startDate);
    const end = new Date(endDate);
    const diffTime = Math.abs(end - start);
    const diffDays = Math.ceil(diffTime / (1000 * 60 * 60 * 24));
    return diffDays;
}

// Экспорт функций в глобальную область видимости
window.getCurrentLocation = getCurrentLocation;
window.previewImage = previewImage;
window.formatCost = formatCost;