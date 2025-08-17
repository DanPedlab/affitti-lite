# Affitti Lite — Pacchetto GitHub Actions (APK senza Android Studio)

## Come ottenere l'APK
1. Crea un repository su GitHub e carica **tutto** il contenuto di questa cartella (inclusa `.github/workflows/build.yml`).
2. Vai nella tab **Actions** del repo → apri **Build APK** → **Run workflow**.
3. A fine job, scarica l'artifact **AffittiLite-debug-apk** (dentro trovi `app-debug.apk`).

**Nota:** Il workflow scarica Gradle 8.7 e l'SDK Android API 34 al volo, quindi non serve il Gradle wrapper nel repo.