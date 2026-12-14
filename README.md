# Tracks App - DSA

Nom: Marc Sans

App Android que consumeix el servei de Tracks del backend (Jersey + Swagger) fent servir Retrofit i un RecyclerView.

## Funcionalitats
- Llistat de tots els tracks del servei en un RecyclerView (`GET /tracks`).
- Afegir un track nou amb el botó "Afegir track" (`POST /tracks`).
- En clicar un track s'obre una altra activity on es poden editar el títol i el cantant (`GET /tracks/{id}` i `PUT /tracks`).
- Esborrar un track, des de la icona de la paperera de la llista o des de la pantalla d'edició (`DELETE /tracks/{id}`).

## Estructura
- `Track`: model, amb els mateixos camps que al backend (id, title, singer).
- `TracksService`: interfície de Retrofit amb les crides al servei.
- `ApiClient`: crea el Retrofit amb el converter de Gson.
- `MyAdapter`: adapter del RecyclerView.
- `MainActivity`: llista de tracks.
- `TrackActivity`: crear / editar / esborrar un track.

## Com provar-ho
1. Arrencar el backend (`Main`), que queda a `http://localhost:8080/dsaApp/` (Swagger a `http://localhost:8080/swagger/`).
2. Obrir el projecte amb Android Studio i executar-lo a l'emulador.
3. Des de l'emulador el localhost del PC és `10.0.2.2`, per això a `ApiClient` la URL és `http://10.0.2.2:8080/dsaApp/`. Amb un mòbil real s'ha de canviar per la IP del PC.

## Gradle
- Les dependències (Retrofit, Gson, RecyclerView, AppCompat) estan al `build.gradle` de l'**app**, no al del projecte.
- S'utilitza `implementation` en lloc de `compile`, que està deprecat.
- Totes les llibreries `com.android.*` / `androidx` són de versions compatibles entre elles (AGP 8.6.1, compileSdk 35).
- Com que el backend va per http s'ha posat `usesCleartextTraffic="true"` al manifest.
