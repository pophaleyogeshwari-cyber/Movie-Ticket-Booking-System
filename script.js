/* script.js - frontend logic (uses existing servlet endpoint '/BookTicketServlet') */

const bookingModal = document.getElementById('bookingModal');
const seatMapEl = document.getElementById('seatMap');
const sumSeats = document.getElementById('sumSeats');
const sumPrice = document.getElementById('sumPrice');
const sumTotal = document.getElementById('sumTotal');
const sumTitle = document.getElementById('sumTitle');
const modalTitle = document.getElementById('modalTitle');
const modalPrice = document.getElementById('modalPrice');
const modalPoster = document.getElementById('modalPoster');
const custName = document.getElementById('custName');
const messageEl = document.getElementById('message');

let current = { title: '', price: 0, seats: [], selected: new Set() };

/* Scroll helper */
function scrollToCatalog() {
  document.getElementById('catalog').scrollIntoView({ behavior: 'smooth' });
}

/* Quick demo */
function openSampleBooking() {
  const firstCard = document.querySelector('.card');
  openBookingFromElement(firstCard);
}

/* When user clicks Book Now on a card */
function openBookingFromCard(btn) {
  // btn is the clicked button; find ancestor .card
  const card = btn.closest('.card');
  openBookingFromElement(card);
}

function openBookingFromElement(card) {
  const title = card.getAttribute('data-title') || 'Movie';
  const price = Number(card.getAttribute('data-price') || 0);
  const poster = card.querySelector('.poster').style.backgroundImage || '';
  openBooking(title, price, poster);
}

/* Open modal and build seat map */
function openBooking(title, price, poster ='') {
  current.title = title;
  current.price = price;
  current.selected.clear();

  modalTitle.innerText = title;
  sumTitle.innerText = title;
  modalPrice.innerText = `₹${price}`;
  sumPrice.innerText = `₹${price}`;
  sumSeats.innerText = '0';
  sumTotal.innerText = '₹0';
  custName.value = '';
  messageEl.innerText = '';

  // poster: accept either a CSS url(...) string or a plain path and normalize
  if (poster) {
    // if poster already looks like url(...), use it, otherwise wrap
    const p = String(poster).trim();
    if (p.startsWith('url(') || p.startsWith('URL(')) modalPoster.style.backgroundImage = p;
    else modalPoster.style.backgroundImage = `url('${p}')`;
  } else {
    modalPoster.style.backgroundImage = "url('https://via.placeholder.com/200x120?text=Poster')";
  }

  // show modal
  bookingModal.setAttribute('aria-hidden','false');

  // build seat map - for this demo we generate 40 seats and random booked seats
  buildSeatMap(40);
}

/* Close modal */
function closeBooking() {
  bookingModal.setAttribute('aria-hidden','true');
  // clear seat map
  seatMapEl.innerHTML = '';
}

/* Build seat grid with some seats marked booked */
function buildSeatMap(count) {
  seatMapEl.innerHTML = '';
  current.seats = [];
  // generate seat numbers: R1..R5 x C1..C8 etc (we'll do S1..S40)
  for (let i=1;i<=count;i++){
    const s = `S${i}`;
    const el = document.createElement('div');
    el.className = 'seat';
    el.innerText = s;
    el.dataset.seat = s;

    // randomly mark some as booked for demo (but deterministic)
    const bookedProbability = 0.12;
    const rand = ( ( (i * 73) % 97) / 97 ); // deterministic-ish pseudo-rand
    if (rand < bookedProbability) {
      el.classList.add('booked');
    } else {
      el.onclick = () => toggleSeatSelect(el);
    }

    seatMapEl.appendChild(el);
    current.seats.push(s);
  }

  // reset summary
  syncSummary();
}

/* Toggle seat selection */
function toggleSeatSelect(el) {
  const seat = el.dataset.seat;
  if (el.classList.contains('booked')) return;
  if (el.classList.contains('chosen')) {
    el.classList.remove('chosen');
    current.selected.delete(seat);
  } else {
    // limit maximum 6 seats per booking (example)
    if (current.selected.size >= 6) {
      showMessage('You can book up to 6 seats at once.', true);
      return;
    }
    el.classList.add('chosen');
    current.selected.add(seat);
  }
  syncSummary();
}

/* Update summary panel */
function syncSummary() {
  const seats = Array.from(current.selected);
  sumSeats.innerText = seats.length ? seats.join(', ') : '0';
  const price = current.price || 0;
  sumPrice.innerText = `₹${price}`;
  const total = price * seats.length;
  sumTotal.innerText = `₹${total}`;
}

/* show message */
function showMessage(msg, isError=false) {
  messageEl.style.color = isError ? '#ff9f9f' : '#b6e3a6';
  messageEl.innerText = msg;
}

/* Confirm booking - send to servlet endpoint */
function confirmBooking() {
  const seats = Array.from(current.selected);
  const name = custName.value && custName.value.trim();
  if (!name) {
    showMessage('Please enter your name.', true);
    return;
  }
  if (seats.length === 0) {
    showMessage('Please select at least one seat.', true);
    return;
  }

  // Prepare form data - for compatibility with your servlet we send as application/x-www-form-urlencoded
  // We will send multiple requests: one per seat (simple approach) OR a single aggregated record.
  // Your original servlet inserts a single booking record (movie, tickets, total) — we'll call it once with number of tickets.
  const tickets = seats.length;
  const total = (current.price || 0) * tickets;

  // disable confirm button while processing
  const btn = document.getElementById('confirmBtn');
  btn.disabled = true;
  btn.innerText = 'Processing...';

  // Prepare URL-encoded body
  const body = new URLSearchParams();
  body.append('movie', current.title);
  body.append('tickets', String(tickets));
  body.append('total', String(total));

  // send to backend endpoint
  // when running the included Java server, use the same origin: POST /book
  fetch('/book', {
    method: 'POST',
    headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
    body: body.toString()
  })
  .then(r => r.text())
  .then(text => {
    // For a nicer UX we'll mark seats as booked in UI
    document.querySelectorAll('.seat.chosen').forEach(el => {
      el.classList.remove('chosen');
      el.classList.add('booked');
      el.onclick = null;
    });
    current.selected.clear();
    syncSummary();
    showMessage('✔ Booking successful! Check details below.');
    // show server response
    messageEl.innerHTML += `<div style="margin-top:8px; color:#d8e9ff; font-size:13px;">${text}</div>`;
  })
  .catch(err => {
    console.error(err);
    showMessage('Booking failed — please try again.', true);
  })
  .finally(() => {
    btn.disabled = false;
    btn.innerText = 'Confirm & Pay';
  });
}

/* close on escape */
document.addEventListener('keydown', e => {
  if (e.key === 'Escape') closeBooking();
});

/* Mobile nav toggle for header */
function toggleNav() {
  const header = document.querySelector('.site-header');
  if (!header) return;
  header.classList.toggle('nav-open');
}

