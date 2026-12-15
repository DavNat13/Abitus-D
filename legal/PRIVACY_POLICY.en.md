# Abitus-D privacy policy

Version 2026-12. Date: December 1, 2026.

Draft for personal use. If the app is shared beyond the author's circle of friends, a professional must review this text.

## 1. Controller and contact

Abitus-D is a personal and free app with no commercial purpose. Contact for any question or complaint: app.abitus.d@gmail.com.

## 2. What data we process and why

- Email and password (stored only as an Argon2id hash): to create your account and let you sign in.
- Language, units and preferences: to adapt the app to you.
- Your email, to tell you when there is a new version of the app. You can ask not to receive these by writing to support.
- Location while you look at Cardio or the ready screen, so the GPS is ready; those positions are neither stored nor sent.
- Workouts, sets, loads, routines and goals: so the app works and computes your progress.
- Devices with an active session (name, app version, dates): to protect your account and warn you about new sign-ins.
- IP address, stored only as a one-way keyed hash: to limit abuse.

- Location during a GPS activity (only if you grant the system permission, which you can withdraw): distance, pace and route are measured. Raw points stay on your phone and are deleted when you finish; only the simplified route and its summaries (splits, pace and elevation profile) are stored and synced. It is sensitive data: it is not shared with other users and never written to logs.
- Weather at the start of an activity (optional, can be turned off in Cardio settings): temperature, humidity, wind, sky and altitude.

- Health Connect (only if you connect it and grant the permissions, which you can remove at any time): heart rate, steps, sleep and resting heart rate are read. Only summaries are kept (average, maximum and minutes per zone of each activity; steps, sleep hours and resting heart rate of the day). Raw series are never stored, nothing is written to Health Connect and nothing is shared with third parties.
- Steps during an activity from the phone step counter (physical activity permission): only the total and the average cadence.

## 3. Legal basis and consent

When you register you accept this policy and the terms of use, and you confirm that you are 18 or older. We store the accepted version and the date.

## 4. Who we share it with

No one, except the technical providers that run the service:

- Vercel: hosts the server.
- Neon: hosts the database (Sao Paulo region, Brazil).
- Google (Gmail): sends the account emails.
- OpenFreeMap: serves the base map behind the route. It receives the map area you are viewing, with no account, key or cookies. Offline, the route is drawn without a map.
- Esri (ArcGIS): only in the satellite map view, when the version includes it. It receives the map area you are viewing, your IP address and the app key; it does not receive your name or account.
- Open-Meteo: serves the weather on the Home card and the weather page. It receives your location rounded to about 1 km each time the weather refreshes (when you open Home and every 15 minutes while it is on screen). Under its terms, its server logs are deleted after 90 days and may contain coordinates; it does not receive your name or account. You can turn it off.
- OpenStreetMap Nominatim: only when your phone cannot resolve the weather place name. It receives your location rounded to about 1 km to get the commune, city and region; it does not receive your identity or training data. It stops when you turn the weather off.
- GitHub: every few hours the app asks which is the latest published version. It sends no data about you; GitHub only sees the request, like any page visit. If the app crashes, it keeps on your phone a report with the version and where it failed, without your data; it is only sent if you share it from About.

There is no advertising, no third-party analytics and no sale of data.

## 5. Where and for how long

Your data is stored on your phone and in the service database while you have an account. Verification codes expire after 10 minutes and technical security records are deleted periodically. What you delete in the app goes to a trash for 30 days and is then removed. If you delete your account, all your data is deleted from the server at once; we send you a confirmation email and do not keep your address after sending it. Server backups are purged according to their retention cycle.

## 6. Your rights

You can access, correct and export your data (JSON, CSV or GPX), withdraw consents and delete your account from Profile, Settings. You can also ask support by email.

## 7. Security

We use encrypted connections, Argon2id passwords, a phone database encrypted with AES-256 and end-to-end encryption for your health data (heart rate, measurements and injuries): the server only keeps encrypted text it cannot read. Local backups you save are encrypted with your account key and stay where you choose; we never receive them. We also use per-device sessions you can end and rotating tokens. No measure is infallible, but we protect your data as well as we can.

## 8. Minimum age

The app is only for people aged 18 or older.

## 9. Changes

If this policy changes materially, we will tell you in the app and by email, and ask you to accept it again.
