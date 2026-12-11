# DSAShooterAndroid

## Segundo mínimo - EJ2 (Franklin): consultar los miembros del equipo

### Qué está implementado

**Backend** (repo DSA-Proyecto, rama `franklin/minimo2`)
- Ruta dummy `GET /dsaApp/user/{id}/team` en `TeamService`. Escribe un mensaje por consola y devuelve un JSON fijo (sin base de datos):
  ```json
  {"team":"porxinos","members":[
    {"name":"Juan","avatar":"https://cdn.pixabay.com/photo/2017/07/11/15/51/kermit-2493979_1280.png","points":250},
    {"name":"Palomo","avatar":"https://cdn.pixabay.com/photo/2017/07/11/15/51/kermit-2493979_1280.png","points":200}]}
  ```
- Clases `Team` y `Member`. La ruta aparece en Swagger, en el grupo `user`.

**App Android** (esta rama, `franklin/minimo2`)
- `ApiService` (Retrofit) con `@GET("user/{id}/team")` y `ApiClient` (Retrofit + Gson).
- `TeamActivity`: pide el equipo del usuario logueado (el `jugadorId` que llega del menú o el guardado en SharedPreferences) y muestra los miembros en un `RecyclerView` (`MemberAdapter`, `item_member.xml`): imagen (con Glide), nombre y puntos.
- Botón **"Mi equipo"** en el menú principal (`MenuActivity`) que abre `TeamActivity`.
- Dependencias añadidas: Retrofit, converter-gson, Glide y RecyclerView.

### Qué funciona
- El backend compila (`mvn compile`) y la ruta responde con el JSON de arriba (probado en local, ver capturas).
- La app compila (`gradlew assembleDebug`).

### Qué falta / notas
- La URL base de la app es `http://10.0.2.2:8080/dsaApp/` (el backend en el PC, visto desde el emulador), porque la ruta todavía no está desplegada en dsa6. Cuando lo esté, basta con cambiar `ApiClient.BASE_URL`.
- No hay captura de `TeamActivity` en el emulador: la imagen del sistema del AVD está incompleta (le falta `kernel-ranchu`) y el emulador no arranca. Hay que reinstalar la imagen desde el SDK Manager de Android Studio y sacar la captura.
- El equipo es fijo (dummy); no hay tabla de equipos en la base de datos.

### Capturas

Swagger con la ruta `GET /user/{id}/team`:

![Swagger](docs/minimo2/swagger.png)

Respuesta de la ruta:

![Respuesta](docs/minimo2/respuesta_team.png)
