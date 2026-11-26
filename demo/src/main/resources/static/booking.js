const $ = selector => document.querySelector(selector);
const filters = $('#search');
const trips = $('#trips');
const booking = $('#booking');
const purchase = $('#purchase');
const adminTools = $('#admin-tools');
const ticketStorageKey = 'puc.purchasedTickets';
const purchased = purchase ? readPurchased() : [];

function readPurchased() {
    try {
        const items = JSON.parse(localStorage.getItem(ticketStorageKey) ?? '[]');
        return Array.isArray(items) ? items.filter(item =>
            Number.isInteger(item?.id) && item.trip?.bus && item.trip?.route?.startCity &&
            item.trip.route.endCity && typeof item.trip.departureAt === 'string') : [];
    } catch {
        return [];
    }
}

function savePurchased() {
    try {
        localStorage.setItem(ticketStorageKey, JSON.stringify(purchased.map(({ id, trip }) => ({ id, trip }))));
    } catch {
    }
}
let passenger;
let selectedTrip;
let routes = [];
let searchVersion = 0;
let searchTimer;

async function request(path, method = 'GET', body) {
    const response = await fetch(path, {
        method,
        ...(body === undefined ? {} : {
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(body)
        })
    });
    if (!response.ok) {
        const error = await response.json().catch(() => ({}));
        const messages = {
            400: 'Проверьте введённые данные.',
            404: 'Запись не найдена.',
            409: 'Операция недоступна. Проверьте наличие мест или данные пассажира.'
        };
        throw new Error(error.detail || error.message || messages[response.status] || 'Запрос не выполнен.');
    }
    return response.status === 204 ? null : response.json();
}

function fillOptions(select, items, label, placeholder) {
    const previous = select.value;
    select.replaceChildren(new Option(placeholder, ''));
    for (const item of items) select.add(new Option(label(item), item.id));
    if ([...select.options].some(option => option.value === previous)) select.value = previous;
}

function routeLabel(route) {
    return route.startCity.name + ' → ' + route.endCity.name;
}

function departureLabel(trip) {
    return new Date(trip.departureAt).toLocaleString('ru-RU', {
        day: 'numeric', month: 'long', year: 'numeric', hour: '2-digit', minute: '2-digit'
    });
}

function text(tag, value, className) {
    const element = document.createElement(tag);
    element.textContent = value;
    if (className) element.className = className;
    return element;
}

function closeBooking() {
    selectedTrip = undefined;
    booking.hidden = true;
    $('#purchase-status').textContent = '';
}

function showTrips(items) {
    trips.replaceChildren();
    for (const trip of items) {
        const card = document.createElement('li');
        const info = document.createElement('div');
        info.append(text('h3', routeLabel(trip.route)),
            text('p', departureLabel(trip)),
            text('p', 'Автобус №' + trip.bus.id + ' · Свободных мест: ' + trip.availableSeats, 'muted'));
        const button = text('button', trip.availableSeats ? 'Выбрать билет' : 'Мест нет');
        button.type = 'button';
        button.disabled = !trip.availableSeats;
        button.addEventListener('click', () => {
            selectedTrip = trip;
            $('#selection').textContent = routeLabel(trip.route) + ' · ' + departureLabel(trip);
            $('#purchase-status').textContent = '';
            booking.hidden = false;
            booking.scrollIntoView({ block: 'nearest' });
            purchase.elements.surname.focus();
        });
        card.append(info, button);
        trips.append(card);
    }
}

async function loadTrips() {
    clearTimeout(searchTimer);
    const version = ++searchVersion;
    const from = $('#filter-start').value;
    const to = $('#filter-end').value;
    const date = $('#date').value;
    const query = $('#query').value.trim().toLocaleLowerCase('ru');
    const matchingRoutes = routes.filter(route =>
        (!from || String(route.startCity.id) === from) &&
        (!to || String(route.endCity.id) === to) &&
        query.split(/\s+/).every(word => routeLabel(route).toLocaleLowerCase('ru').includes(word)));
    $('#search-status').textContent = 'Ищем билеты…';
    try {
        const results = await Promise.all(matchingRoutes.map(route => request(
            '/routes/' + route.id + '/trips' + (date ? '?date=' + encodeURIComponent(date) : ''))));
        if (version !== searchVersion) return;
        const items = results.flat().sort((a, b) => a.departureAt.localeCompare(b.departureAt));
        showTrips(items);
        $('#search-status').textContent = items.length ? '' : 'Билеты по этим условиям не найдены.';
    } catch (error) {
        if (version === searchVersion) $('#search-status').textContent = error.message;
    }
}

filters?.addEventListener('submit', event => {
    event.preventDefault();
    closeBooking();
    loadTrips();
});

filters?.addEventListener('input', () => {
    ++searchVersion;
    clearTimeout(searchTimer);
    closeBooking();
    trips.replaceChildren();
    searchTimer = setTimeout(loadTrips, 180);
});

$('#close-booking')?.addEventListener('click', closeBooking);

function renderPurchased() {
    const list = $('#purchased-tickets');
    list.replaceChildren();
    $('#purchased').hidden = purchased.length === 0;
    for (const item of purchased) {
        const row = document.createElement('li');
        const info = document.createElement('div');
        info.append(text('h3', 'Билет №' + item.id + ' · ' + routeLabel(item.trip.route)),
            text('p', departureLabel(item.trip) + ' · Автобус №' + item.trip.bus.id),
            text('p', 'Рейс №' + item.trip.id + (item.name ? ' · Пассажир: ' + item.name : '')));
        const button = text('button', 'Отменить билет', 'secondary danger');
        button.type = 'button';
        button.addEventListener('click', async () => {
            button.disabled = true;
            try {
                await cancelTicket(item.id);
            } catch (error) {
                $('#ticket-status').textContent = error.message;
                button.disabled = false;
            }
        });
        row.append(info, button);
        list.append(row);
    }
}

async function cancelTicket(id) {
    await request('/tickets/' + id, 'DELETE');
    const index = purchased.findIndex(item => String(item.id) === String(id));
    if (index !== -1) {
        purchased.splice(index, 1);
        savePurchased();
    }
    renderPurchased();
    $('#ticket-status').textContent = 'Билет №' + id + ' отменён.';
    loadTrips();
}

purchase?.addEventListener('submit', async event => {
    event.preventDefault();
    const trip = selectedTrip;
    if (!trip) return;
    const data = Object.fromEntries(new FormData(purchase));
    data.residentCityId = Number(data.residentCityId);
    const digits = data.telephoneNum.replace(/\D/g, '').length;
    if (digits < 7 || digits > 15) {
        $('#purchase-status').textContent = 'Телефон должен содержать от 7 до 15 цифр.';
        purchase.elements.telephoneNum.focus();
        return;
    }
    const key = JSON.stringify(data);
    const button = purchase.querySelector('button[type="submit"]');
    button.disabled = true;
    $('#purchase-status').textContent = 'Оформляем билет…';
    try {
        if (passenger?.key !== key) {
            const result = await request('/passengers', 'POST', data);
            passenger = { key, id: result.userId };
        }
        const ticket = await request('/trips/' + trip.id + '/tickets', 'POST', { userId: passenger.id });
        purchased.push({ id: ticket.id, trip, name: [data.surname, data.name, data.patronymic].join(' ') });
        savePurchased();
        renderPurchased();
        $('#ticket-status').textContent = 'Билет №' + ticket.id + ' оформлен.';
        closeBooking();
        $('#purchased').scrollIntoView({ block: 'nearest' });
        loadTrips();
    } catch (error) {
        $(booking.hidden ? '#ticket-status' : '#purchase-status').textContent = error.message;
    } finally {
        button.disabled = false;
    }
});

async function refreshRoutes() {
    routes = await request('/routes');
    if (adminTools) {
        fillOptions($('#create-trip').elements.routeId, routes, routeLabel, 'Выберите маршрут');
    }
    if (filters) await loadTrips();
}

function connectForm(id, statusId, submit) {
    const form = $(id);
    const status = $(statusId);
    form.addEventListener('submit', async event => {
        event.preventDefault();
        const button = form.querySelector('button');
        button.disabled = true;
        status.textContent = '';
        try {
            await submit(Object.fromEntries(new FormData(form)), status);
        } catch (error) {
            status.textContent = error.message;
        } finally {
            button.disabled = false;
        }
    });
}

async function loadBuyers() {
    const status = $('#buyer-status');
    try {
        const tickets = await request('/admin/buyers');
        const buyers = new Map();
        for (const ticket of tickets) {
            if (!buyers.has(ticket.userId)) buyers.set(ticket.userId, []);
            buyers.get(ticket.userId).push(ticket);
        }

        const list = $('#buyers');
        list.replaceChildren();
        for (const items of buyers.values()) {
            const buyer = items[0];
            const active = items.filter(ticket => !ticket.cancelledAt).length;
            const row = document.createElement('li');
            row.className = 'buyer-card';
            const heading = document.createElement('div');
            heading.append(text('h3', buyer.surname + ' ' + buyer.name),
                text('p', 'Пассажир №' + buyer.userId + ' · Всего билетов: ' + items.length +
                    ' · Действующих: ' + active));
            const ticketList = document.createElement('ul');
            ticketList.className = 'buyer-tickets';

            for (const ticket of items) {
                const ticketRow = document.createElement('li');
                const info = document.createElement('div');
                info.append(text('h3', 'Билет №' + ticket.ticketId + ' · ' +
                        ticket.originName + ' → ' + ticket.destinationName),
                    text('p', departureLabel(ticket) + ' · Автобус №' + ticket.busId +
                        ' · Рейс №' + ticket.tripId),
                    text('p', ticket.cancelledAt ? 'Отменён' : 'Действует', 'muted'));

                if (ticket.cancelledAt) {
                    ticketRow.append(info);
                } else {
                    const button = document.createElement('button');
                    button.type = 'button';
                    button.className = 'admin-ticket secondary';
                    button.append(info, text('span', 'Отменить билет', 'danger-label'));
                    button.addEventListener('click', async () => {
                        if (!window.confirm('Отменить билет №' + ticket.ticketId + '?')) return;
                        button.disabled = true;
                        try {
                            await request('/tickets/' + ticket.ticketId, 'DELETE');
                            await loadBuyers();
                        } catch (error) {
                            status.textContent = error.message;
                        } finally {
                            button.disabled = false;
                        }
                    });
                    ticketRow.append(button);
                }
                ticketList.append(ticketRow);
            }
            row.append(heading, ticketList);
            list.append(row);
        }
        status.textContent = tickets.length ? '' : 'Покупок пока нет.';
    } catch (error) {
        status.textContent = error.message;
    }
}

async function initialize() {
    if (purchase) renderPurchased();
    const cities = await request('/cities');
    if (filters) {
        fillOptions($('#city'), cities, city => city.name, 'Выберите город');
        fillOptions($('#filter-start'), cities, city => city.name, 'Любой город');
        fillOptions($('#filter-end'), cities, city => city.name, 'Любой город');
    }
    await refreshRoutes();

    if (adminTools) {
        await loadBuyers();
        const routeForm = $('#create-route');
        fillOptions(routeForm.elements.startCityId, cities, city => city.name, 'Выберите город');
        fillOptions(routeForm.elements.endCityId, cities, city => city.name, 'Выберите город');
        const buses = await request('/buses');
        fillOptions($('#create-trip').elements.busId, buses,
            bus => 'Автобус №' + bus.id + ' · мест: ' + bus.seats, 'Выберите автобус');
    }
}

if (adminTools) {
    connectForm('#create-route', '#route-status', async (data, status) => {
        const route = await request('/routes', 'POST', {
            startCityId: Number(data.startCityId), endCityId: Number(data.endCityId)
        });
        status.textContent = 'Маршрут ' + routeLabel(route) + ' создан.';
        await refreshRoutes().catch(() => {
            status.textContent = 'Маршрут сохранён. Обновите страницу для загрузки списка.';
        });
    });
    connectForm('#create-trip', '#trip-status', async (data, status) => {
        const trip = await request('/routes/' + data.routeId + '/trips', 'POST', {
            busId: Number(data.busId), departureAt: data.departureAt
        });
        status.textContent = 'Рейс №' + trip.id + ' добавлен.';
    });
    connectForm('#cancel', '#cancel-status', async (data, status) => {
        await request('/tickets/' + data.ticketId, 'DELETE');
        await loadBuyers();
        status.textContent = 'Билет №' + data.ticketId + ' отменён.';
    });
}

initialize().catch(error => { $(adminTools ? '#buyer-status' : '#search-status').textContent = error.message; });
