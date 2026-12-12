// Usage: cd seed && npm install && node seed.js   (needs seed/serviceAccountKey.json)
// Doc IDs are deterministic, so re-running overwrites instead of duplicating.
const admin = require("firebase-admin");

admin.initializeApp({ credential: admin.credential.cert(require("./serviceAccountKey.json")) });
const db = admin.firestore();

const AMENITIES = ["WiFi", "Charging Point", "Water Bottle", "Blanket", "Reading Light"];
const BUSES = [
  ["Himachal Express", "AC"], ["Royal Volvo", "AC"], ["Punjab Roadways", "NON_AC"],
  ["Shiv Travels", "NON_AC"], ["Night Rider", "AC"], ["City Link", "NON_AC"],
];

// [from, to, duration (min), base price, departure slots]
const ROUTES = [
  ["Chandigarh", "Delhi", 330, 450, ["06:00", "13:30", "22:00"]],
  ["Delhi", "Chandigarh", 330, 450, ["07:00", "15:00", "23:00"]],
  ["Chandigarh", "Shimla", 240, 300, ["06:30", "14:00"]],
  ["Delhi", "Jaipur", 340, 500, ["05:30", "12:00", "21:30"]],
];

const pad = (n) => String(n).padStart(2, "0");
const ymd = (d) => `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())}`;
const hm = (mins) => `${pad(Math.floor(mins / 60) % 24)}:${pad(mins % 60)}`;

async function main() {
  const batch = db.batch();
  let count = 0;
  for (let day = 0; day < 7; day++) {
    const d = new Date();
    d.setDate(d.getDate() + day);
    const date = ymd(d);
    ROUTES.forEach(([from, to, duration, base, slots], r) => {
      slots.forEach((dep, i) => {
        const k = day * 7 + r * 3 + i; // deterministic variety
        const [busName, busType] = BUSES[k % BUSES.length];
        const [h, m] = dep.split(":").map(Number);
        const bookedSeats = [...new Set(Array.from({ length: k % 6 }, (_, j) => ((k * 7 + j * 11) % 40) + 1))];
        const id = `${from}_${to}_${date}_${dep.replace(":", "")}`.toLowerCase();
        batch.set(db.collection("trips").doc(id), {
          from, to, date,
          departureTime: dep,
          arrivalTime: hm(h * 60 + m + duration),
          price: base + (busType === "AC" ? 200 : 0) + (k % 4) * 50,
          busName, busType,
          amenities: AMENITIES.filter((_, j) => (k + j) % 2 === 0 || (busType === "AC" && j < 2)),
          totalSeats: 40,
          bookedSeats,
        });
        count++;
      });
    });
  }
  await batch.commit();
  console.log(`Seeded ${count} trips`);
}

main().catch((e) => { console.error(e); process.exit(1); });
