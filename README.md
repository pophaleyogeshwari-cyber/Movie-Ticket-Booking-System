# Movie Ticket Booking — Local Project

This workspace contains a small movie ticket booking demo (frontend + lightweight Java backend) you can run locally.

High level
- Frontend: `index.html`, `style.css`, `script.js` — responsive UI with a booking modal and seat selection.
- Backend: `SimpleBookingServer.java` — a tiny embedded Java HTTP server that serves the static files and accepts POST `/book` requests. Bookings are stored in memory and viewable at `/bookings`.
- Extras: `MovieTicketBooking.java` — a standalone Java CLI demo (separate from the web flow).

Files in this project
- `index.html` — main page / UI
- `style.css` — site styles (modern glass design and animations)
- `script.js` — frontend logic (opens modal, builds seat map, posts bookings to `/book`)
- `SimpleBookingServer.java` — embedded HTTP server (serves files and accepts bookings)
- `MovieTicketBooking.java` and `movie ticket booking.java` — console/demo Java app (unchanged)

Quick start (Windows PowerShell)
1. Open PowerShell and change to the project folder:

```powershell
cd "c:\Users\akank\OneDrive\Desktop\movie ticket booking"
```

2. Compile the Java server and run it:

```powershell
javac SimpleBookingServer.java
java SimpleBookingServer
```

3. Open a browser at `http://localhost:8000` to view the site. Use the UI to book seats.

4. View saved bookings (in-memory) at `http://localhost:8000/bookings`.
  
Image assets
 - Place the poster image you attached into `assets/kgf3.jpg` so the site shows the real poster for KGF 3.
 You can save the attached image file with that exact filename in the `assets` folder inside the project.

Notes and behavior
- Bookings are stored in-memory for the duration of the Java process. Restarting the server clears them.
- The frontend sends a form-encoded POST to `/book` with `movie`, `tickets`, and `total` fields. The server responds with a confirmation message.
- Seat selection is managed on the client in `script.js`. If you want server-side seat locking/validation, ask and I'll extend the server to accept seat IDs and persist bookings.

How I will work going forward
- I will only modify files when you specifically ask me to. If you tell me to change something, I'll update the smallest set of files needed and let you review the change before doing more.

Troubleshooting
- If port 8000 is already in use, edit `SimpleBookingServer.java` and change `PORT` then recompile.
- If the server cannot find static files, ensure you run it from this project directory.

Want this packaged?
- I can create a ZIP of the full project or scaffold a Maven/Gradle project for a more production-like setup — tell me which you prefer.

Questions or next steps
- Want server-side seat locking / persist to a file or SQLite? I can implement that next.
- Want a dark-mode toggle or improved poster images? I can add those.

---
Made incremental changes only to files you asked about (CSS, header/nav, JS endpoint), and added the small Java server so you can run end-to-end locally.
